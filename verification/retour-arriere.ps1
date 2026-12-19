<#
    MP3-13 — Vérification de la livraison et du retour arrière.

    Le script utilise uniquement les images publiées dans GHCR :
    aucune compilation (mvnw) ni construction d'image (docker build).

      1. Vérifier Docker.
      2. Vérifier les deux images publiques et les télécharger.
      3. Préparer un volume de données neuf.
      4. Lancer la version précédente, ajouter et sauvegarder des tâches.
      5. Lancer la version récente avec le même volume.
      6. Revenir à la version précédente avec le même volume.
      7. Faire le bilan.

    Utilisation (PowerShell, depuis la racine du dépôt) :
        .\verification\retour-arriere.ps1
        .\verification\retour-arriere.ps1 -SansPause

    La clé RAPPORTS_CLE utilisée est fictive.
#>
param(
    [string] $Image = "ghcr.io/heisdearest/taskflow",
    [string] $VersionPrecedente = "1.2.0-SNAPSHOT",
    [string] $VersionRecente = "1.2.0",
    [string] $Volume = "taskflow-data-m5-retour",
    [switch] $SansPause
)

$ErrorActionPreference = "Stop"

# Sortie des conteneurs en UTF-8 (accents)
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
$OutputEncoding = New-Object System.Text.UTF8Encoding $false

$precedente = "${Image}:$VersionPrecedente"
$recente = "${Image}:$VersionRecente"
$verifications = New-Object System.Collections.Generic.List[object]

function Write-Etape([string] $titre) {
    Write-Host ""
    Write-Host ("=" * 64) -ForegroundColor Cyan
    Write-Host " $titre" -ForegroundColor Cyan
    Write-Host ("=" * 64) -ForegroundColor Cyan
}

function Add-Verification([string] $libelle, [bool] $reussi) {
    $verifications.Add([pscustomobject]@{ Libelle = $libelle; Reussi = $reussi })
    if ($reussi) {
        Write-Host "  [OK]    $libelle" -ForegroundColor Green
    } else {
        Write-Host "  [ECHEC] $libelle" -ForegroundColor Red
    }
}

function Wait-Capture {
    if (-not $SansPause) {
        Write-Host ""
        Read-Host "Capture d'écran possible. Appuyer sur Entrée pour continuer" | Out-Null
    }
}

function Find-Docker {
    $commande = Get-Command docker -ErrorAction SilentlyContinue
    if ($commande) { return $commande.Source }
    $candidats = @(
        "$env:LOCALAPPDATA\Programs\DockerDesktop\resources\bin\docker.exe",
        "$env:ProgramFiles\Docker\Docker\resources\bin\docker.exe"
    )
    foreach ($chemin in $candidats) {
        if (Test-Path $chemin) { return $chemin }
    }
    throw "Docker est introuvable. Installer et démarrer Docker Desktop."
}

function Invoke-TaskFlow([string] $imageVersion, [string[]] $saisies) {
    Write-Host ""
    Write-Host "Commande :" -ForegroundColor Yellow
    Write-Host "  docker run -i --rm -e APP_ENV=prod -e RAPPORTS_CLE=*** -v ${Volume}:/app/data $imageVersion"
    Write-Host "Saisies envoyées au menu :" -ForegroundColor Yellow
    Write-Host ("  " + (($saisies | ForEach-Object { if ($_ -eq "") { "<Entrée>" } else { $_ } }) -join " | "))
    Write-Host ""

    $sortie = $saisies | & $docker run -i --rm `
        -e APP_ENV=prod `
        -e RAPPORTS_CLE=cle-fictive-retour `
        -v "${Volume}:/app/data" `
        $imageVersion
    $code = $LASTEXITCODE

    $sortie | ForEach-Object { Write-Host $_ }
    return [pscustomobject]@{ Texte = ($sortie -join "`n"); Code = $code }
}

$docker = Find-Docker

# ------------------------------------------------------------------
Write-Etape "Étape 1 — Vérifier Docker"
& $docker version --format "Client : {{.Client.Version}}   Serveur (moteur) : {{.Server.Version}}"
Add-Verification "Le moteur Docker répond" ($LASTEXITCODE -eq 0)
if ($LASTEXITCODE -ne 0) { throw "Démarrer Docker Desktop, puis relancer le script." }

# ------------------------------------------------------------------
Write-Etape "Étape 2 — Vérifier les deux images publiques"

$depot = $Image -replace "^ghcr\.io/", ""
[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
try {
    # Jeton anonyme puis lecture du manifeste : réussit seulement si le paquet est public
    $jeton = (Invoke-RestMethod "https://ghcr.io/token?scope=repository:${depot}:pull").token
    $entetes = @{
        Authorization = "Bearer $jeton"
        Accept = "application/vnd.oci.image.index.v1+json, application/vnd.oci.image.manifest.v1+json"
    }
    $reponse = Invoke-WebRequest -Method Head -UseBasicParsing -Headers $entetes `
        -Uri "https://ghcr.io/v2/$depot/manifests/$VersionRecente"
    $public = $reponse.StatusCode -eq 200
} catch {
    $public = $false
}
Add-Verification "Paquet GHCR accessible sans connexion (public)" $public

foreach ($img in @($precedente, $recente)) {
    Write-Host ""
    Write-Host "docker pull $img" -ForegroundColor Yellow
    & $docker pull $img
    Add-Verification "Image téléchargée : $img" ($LASTEXITCODE -eq 0)
}

Write-Host ""
& $docker image ls $Image --digests
Write-Host ""
foreach ($img in @($precedente, $recente)) {
    $etiquettes = & $docker image inspect $img --format "{{json .Config.Labels}}" | ConvertFrom-Json
    $revision = [string] $etiquettes.'org.opencontainers.image.revision'
    if ($revision.Length -gt 7) { $revision = $revision.Substring(0, 7) }
    Write-Host ("{0,-45} version = {1,-15} commit = {2}" -f $img,
        $etiquettes.'org.opencontainers.image.version', $revision)
}
Wait-Capture

# ------------------------------------------------------------------
Write-Etape "Étape 3 — Préparer un volume de données neuf ($Volume)"
$existant = & $docker volume ls -q --filter "name=^${Volume}$"
if ($existant) {
    & $docker volume rm $Volume | Out-Null
}
& $docker volume create $Volume | Out-Null
& $docker volume ls --filter "name=$Volume"
Add-Verification "Volume $Volume créé (vide)" ($LASTEXITCODE -eq 0)

# ------------------------------------------------------------------
Write-Etape "Étape 4 — Version précédente $VersionPrecedente : ajouter et sauvegarder"
$r = Invoke-TaskFlow $precedente @(
    "1", "Preparer la remise MP3", "Elevee", "2026-12-31",
    "1", "Verifier le retour arriere", "Normale", "",
    "2",
    "7",
    "0", "O"
)
Add-Verification "TaskFlow $VersionPrecedente s'est terminé normalement" ($r.Code -eq 0)
Add-Verification "Deux tâches ajoutées et sauvegardées (« Sauvegarde réussie. »)" (
    $r.Texte.Contains("Preparer la remise MP3") -and
    $r.Texte.Contains("Verifier le retour arriere") -and
    ($r.Texte -match "sauvegard.+es avec succ") -and
    ($r.Texte -match "Sauvegarde r.ussie\."))
Wait-Capture

# ------------------------------------------------------------------
Write-Etape "Étape 5 — Version récente $VersionRecente avec le même volume"
$r = Invoke-TaskFlow $recente @(
    "2",
    "3", "1",
    "1", "Tache creee en 1.2.0", "Basse", "",
    "10",
    "7",
    "0", "O"
)
Add-Verification "TaskFlow $VersionRecente s'est terminé normalement" ($r.Code -eq 0)
Add-Verification "Les tâches de la version précédente sont retrouvées" (
    $r.Texte.Contains("Preparer la remise MP3") -and
    $r.Texte.Contains("Verifier le retour arriere"))
Add-Verification "Tâche 1 terminée, une tâche ajoutée et sauvegardée" (
    ($r.Texte -match "T.che termin.e\.") -and
    ($r.Texte -match "sauvegard.+es avec succ"))
Wait-Capture

# ------------------------------------------------------------------
Write-Etape "Étape 6 — Retour arrière vers $VersionPrecedente (même volume)"
$r = Invoke-TaskFlow $precedente @(
    "2",
    "10",
    "0", "N"
)
Add-Verification "TaskFlow $VersionPrecedente s'est terminé normalement" ($r.Code -eq 0)
Add-Verification "Les trois tâches sont retrouvées après le retour arrière" (
    $r.Texte.Contains("Preparer la remise MP3") -and
    $r.Texte.Contains("Verifier le retour arriere") -and
    $r.Texte.Contains("Tache creee en 1.2.0"))
Add-Verification "Résumé : 1 terminée sur 3 (modification de la version récente conservée)" (
    $r.Texte -match "T.ches termin.es\s*:\s*1" -and
    $r.Texte -match "Nombre total\s*:\s*3")
Wait-Capture

# ------------------------------------------------------------------
Write-Etape "Étape 7 — Bilan"
Write-Host "Images utilisées : téléchargées depuis GHCR (aucun mvnw, aucun docker build)."
Write-Host ""
$reussies = @($verifications | Where-Object { $_.Reussi }).Count
$total = $verifications.Count
$verifications | ForEach-Object {
    $etat = if ($_.Reussi) { "OK   " } else { "ECHEC" }
    Write-Host ("  [{0}] {1}" -f $etat, $_.Libelle)
}
Write-Host ""
if ($reussies -eq $total) {
    Write-Host "RETOUR ARRIÈRE VÉRIFIÉ : $reussies/$total vérifications réussies." -ForegroundColor Green
} else {
    Write-Host "RETOUR ARRIÈRE NON VÉRIFIÉ : $reussies/$total vérifications réussies." -ForegroundColor Red
}
Write-Host ""
Write-Host "Le volume $Volume est conservé pour consultation."
Write-Host "Pour le supprimer : docker volume rm $Volume"

if ($reussies -ne $total) { exit 1 }
