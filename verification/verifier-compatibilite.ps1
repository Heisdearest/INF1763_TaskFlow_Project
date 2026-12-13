$ErrorActionPreference = "Stop"

# Conserver les variables d'environnement initiales
$ancienEnv = $env:APP_ENV
$ancienneCle = $env:RAPPORTS_CLE
$ancienChemin = $env:TASKFLOW_DONNEES

# Configuration isolee pour les tests
$env:APP_ENV = "test"
$env:RAPPORTS_CLE = "cle-fictive-test"
$env:TASKFLOW_DONNEES = "data/taches.tf1"

$racine = Split-Path -Parent $PSScriptRoot
$reference = Join-Path $PSScriptRoot "donnees/S08-taches.tf1"
$test = Join-Path $env:TEMP (
    "TaskFlow-Compatibilite-" + [guid]::NewGuid().ToString()
)

function Verifier($condition, $message) {
    if (-not $condition) {
        throw "FAIL : $message"
    }

    Write-Host "PASS : $message" -ForegroundColor Green
}

function Lire-SortieListe($classpath, $dossier, $message) {
    $entree = Join-Path $dossier "liste-entree.txt"
    $sortie = Join-Path $dossier "liste-sortie.txt"
    Set-Content -LiteralPath $entree -Encoding ASCII -Value @("2", "0", "N")

    $processus = Start-Process -FilePath java `
        -ArgumentList '-Dfile.encoding=UTF-8', '-cp', "`"$classpath`"", 'taskflow.Main' `
        -WorkingDirectory $dossier `
        -RedirectStandardInput $entree `
        -RedirectStandardOutput $sortie `
        -WindowStyle Hidden -Wait -PassThru

    Verifier ($processus.ExitCode -eq 0) $message

    [IO.File]::ReadAllText($sortie, [Text.Encoding]::UTF8)
}

Push-Location $racine

try {
    Write-Host "=== TEST DE COMPATIBILITE TASKFLOW ==="

    Verifier (Test-Path $reference) `
        "Fichier de reference disponible"

    Verifier (Test-Path ".\mvnw.cmd") `
        "Maven Wrapper disponible"

    # Compilation Maven
    & .\mvnw.cmd clean compile dependency:copy-dependencies `
        '-DincludeScope=runtime'

    Verifier ($LASTEXITCODE -eq 0) `
        "Compilation Maven reussie"

    $classes = (Resolve-Path "target/classes").Path
    $dependances = Join-Path (Resolve-Path "target").Path "dependency\*"
    $classpath = "$classes;$dependances"

    # Preparation des anciennes donnees
    New-Item -ItemType Directory `
        -Path "$test\data" -Force | Out-Null

    $fichier = Join-Path $test "data/taches.tf1"
    Copy-Item $reference $fichier

    $hashInitial = (Get-FileHash $reference).Hash

    Verifier ((Get-FileHash $fichier).Hash -eq $hashInitial) `
        "Integrite des anciennes donnees"

    $anciennesLignes = @(Get-Content -Encoding UTF8 $fichier)

    Verifier ($anciennesLignes[0] -eq "TF1") `
        "Format TF1 reconnu"

    Verifier ($anciennesLignes.Count -eq 3) `
        "Deux anciennes taches disponibles"

    Push-Location $test

    try {
        # Chargement des anciennes donnees
        $sortieListe = Lire-SortieListe $classpath $test `
            "Chargement des anciennes donnees"

        $libelleTotal = "Nombre total de t$([char]0x00E2)ches"
        Verifier ($sortieListe.Contains("${libelleTotal} : 2")) `
            "Deux anciennes taches affichees"

        Verifier ((Get-FileHash $fichier).Hash -eq $hashInitial) `
            "Donnees intactes apres consultation"

        # Ajout et sauvegarde
        $sortie = @(
            "1",
            "Test compatibilite Maven",
            "Normale",
            "2027-12-20",
            "7",
            "0",
            "N"
        ) | & java "-Dfile.encoding=UTF-8" `
            -cp $classpath taskflow.Main

        Verifier ($LASTEXITCODE -eq 0) `
            "Ajout et sauvegarde executes"

        $nouvellesLignes = @(Get-Content -Encoding UTF8 $fichier)

        Verifier ($nouvellesLignes.Count -eq 4) `
            "Trois taches sauvegardees"

        Verifier ($nouvellesLignes[0] -eq "TF1") `
            "Format de sauvegarde conserve"

        Verifier ((Get-FileHash $fichier).Hash -ne $hashInitial) `
            "Nouvelle sauvegarde enregistree"

        foreach ($ligne in ($anciennesLignes | Select-Object -Skip 1)) {
            Verifier ($nouvellesLignes -ccontains $ligne) `
                "Ancienne tache conservee"
        }

        # Rechargement apres sauvegarde
        $sortieListe = Lire-SortieListe $classpath $test `
            "Rechargement reussi"

        Verifier ($sortieListe.Contains("${libelleTotal} : 3")) `
            "Trois taches rechargees"

    }
    finally {
        Pop-Location
    }

    Verifier ((Get-FileHash $reference).Hash -eq $hashInitial) `
        "Fichier de reference non modifie"

    Write-Host ""
    Write-Host "COMPATIBILITE VALIDEE" -ForegroundColor Green

}
finally {
    Pop-Location

    # Restaurer les variables d'environnement initiales
    $env:APP_ENV = $ancienEnv
    $env:RAPPORTS_CLE = $ancienneCle
    $env:TASKFLOW_DONNEES = $ancienChemin

    if (Test-Path $test) {
        Remove-Item $test -Recurse -Force
    }
}
