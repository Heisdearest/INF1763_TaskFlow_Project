$ErrorActionPreference = "Stop"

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

Push-Location $racine

try {
    Write-Host "=== TEST DE COMPATIBILITE TASKFLOW ==="

    Verifier (Test-Path $reference) `
        "Fichier de reference disponible"

    Verifier (Test-Path ".\mvnw.cmd") `
        "Maven Wrapper disponible"

    # Compilation Maven
    & .\mvnw.cmd clean package

    Verifier ($LASTEXITCODE -eq 0) `
        "Compilation Maven reussie"

    $classes = (Resolve-Path "target/classes").Path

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
        $sortie = @("2", "0", "N") |
            & java "-Dfile.encoding=UTF-8" `
                -cp $classes taskflow.Main

        Verifier ($LASTEXITCODE -eq 0) `
            "Chargement des anciennes donnees"

        $sortieConcatenee = ($sortie -join "`n")

        Verifier ($sortieConcatenee.Contains(" : 2")) `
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
            -cp $classes taskflow.Main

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
            Verifier ($nouvellesLignes -contains $ligne) `
                "Ancienne tache conservee"
        }

        # Rechargement apres sauvegarde
        $sortie = @("2", "0", "N") |
            & java "-Dfile.encoding=UTF-8" `
                -cp $classes taskflow.Main

        Verifier ($LASTEXITCODE -eq 0) `
            "Rechargement reussi"

        $sortieConcatenee = ($sortie -join "`n")

        Verifier ($sortieConcatenee.Contains(" : 3")) `
            "Trois taches rechargees"

    } finally {
        Pop-Location
    }

    Verifier ((Get-FileHash $reference).Hash -eq $hashInitial) `
        "Fichier de reference non modifie"

    Write-Host ""
    Write-Host "COMPATIBILITE VALIDEE" -ForegroundColor Green

} finally {

    Pop-Location

    if (Test-Path $test) {
        Remove-Item $test -Recurse -Force
    }
}