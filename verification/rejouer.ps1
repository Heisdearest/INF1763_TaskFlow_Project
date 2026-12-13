$ErrorActionPreference = "Stop"

# 1. Determiner les chemins du projet
$projet = Split-Path -Parent $PSScriptRoot
$scenarios = Join-Path $PSScriptRoot "scenarios"
$references = Join-Path $PSScriptRoot "references"
$donnees = Join-Path $PSScriptRoot "donnees"

# 2. Creer un environnement temporaire
$temp = Join-Path $env:TEMP ("TaskFlow-Tests-" + [guid]::NewGuid())
$dependances = Join-Path $temp "dependances"

New-Item -ItemType Directory -Path $dependances -Force | Out-Null

$reussis = 0
$echoues = 0
$ignores = 0

try {

    # 3. Compiler le code actuel de TaskFlow
    Write-Host "Compilation de TaskFlow..." -ForegroundColor Cyan

    Push-Location $projet
    try {
    & .\mvnw.cmd -B clean compile dependency:copy-dependencies `
    "-DincludeScope=runtime" "-DoutputDirectory=$dependances"   
        $codeCompilation = $LASTEXITCODE
    }
    finally {
        Pop-Location
    }

    if ($codeCompilation -ne 0) {
        throw "Echec de la compilation."
    }

    $classes = Join-Path $projet "target\classes"
    $classpath = "$classes;$dependances\*"
    Write-Host "Compilation reussie." -ForegroundColor Green

    # 4. Recuperer automatiquement les scenarios
    $fichiers = @(Get-ChildItem -Path $scenarios `
        -Filter "S*.txt" | Sort-Object Name)

    if ($fichiers.Count -eq 0) {
        throw "Aucun scenario trouve."
    }

    foreach ($scenario in $fichiers) {

        if ($scenario.Name -notmatch "^(S\d+)-") {
            continue
        }

        $id = $Matches[1]
        $reference = Get-ChildItem -Path $references `
            -Filter "$id-*.txt" | Select-Object -First 1

        if ($null -ne $reference) {
            $reference = $reference.FullName
        }

        Write-Host ""
        Write-Host "Execution du scenario $id..." -ForegroundColor Cyan

        # 5. Verifier la presence de la reference
        if ($null -eq $reference -or -not (Test-Path $reference)) {
            Write-Host "$id : IGNORE - Reference absente" `
                -ForegroundColor Yellow

            $ignores++
            continue
        }

        # 6. Creer un environnement independant
        $dossierTest = Join-Path $temp $id

        New-Item -ItemType Directory `
            -Path $dossierTest -Force | Out-Null

        $sortie = Join-Path $dossierTest "sortie.txt"

        # 7. Preparer les donnees initiales si necessaire
        $fixture = Join-Path $donnees "$id-taches.tf1"

        if (Test-Path $fixture) {
            New-Item -ItemType Directory `
                -Path "$dossierTest\data" -Force | Out-Null

            Copy-Item $fixture "$dossierTest\data\taches.tf1"
        }
        elseif ($id -eq "S08") {
            Write-Host "$id : ECHEC - Donnees initiales absentes" `
                -ForegroundColor Red

            $echoues++
            continue
        }

        # 8. Executer automatiquement le scenario
        Push-Location $dossierTest

        try {
            cmd.exe /d /c "java -Dfile.encoding=UTF-8 -Drapports.cle=cle-fictive-test -Drapports.url=https://example.invalid -cp `"$classpath`" taskflow.Main < `"$($scenario.FullName)`" > `"$sortie`" 2>&1"

            $codeSortie = $LASTEXITCODE
        }
        finally {
            Pop-Location
        }

        if ($codeSortie -ne 0 -or -not (Test-Path $sortie)) {

            Write-Host "$id : ECHEC - Erreur d'execution" `
                -ForegroundColor Red

            $echoues++
            continue
        }

        # 9. Comparer les sorties
        $attendu = [System.IO.File]::ReadAllText($reference)
        $obtenu = [System.IO.File]::ReadAllText($sortie)

        # Uniformiser les fins de ligne Windows et Linux
        $attendu = $attendu.Replace("`r`n", "`n")
        $obtenu = $obtenu.Replace("`r`n", "`n")

        $identiques = $attendu -ceq $obtenu

        # 10. Verifier egalement la sauvegarde pour S07
        if ($id -eq "S07") {

            $sauvegarde = Join-Path $dossierTest "data\taches.tf1"
            $sauvegardeReference = Join-Path $donnees "S08-taches.tf1"

            if ((Test-Path $sauvegarde) -and
                (Test-Path $sauvegardeReference)) {

                $a = [System.IO.File]::ReadAllText($sauvegarde)
                $b = [System.IO.File]::ReadAllText($sauvegardeReference)

                $a = $a.Replace("`r`n", "`n")
                $b = $b.Replace("`r`n", "`n")

                $identiques = $identiques -and ($a -ceq $b)
            }
            else {
                $identiques = $false
            }
        }

        # 11. Afficher le resultat
        if ($identiques) {

            Write-Host "$id : REUSSI" -ForegroundColor Green
            $reussis++

        }
        else {

            Write-Host "$id : ECHEC - Difference detectee" `
                -ForegroundColor Red

            Write-Host "Reference : $reference"
            Write-Host "Sortie obtenue : $sortie"

            $echoues++
        }
    }

    # 12. Afficher le bilan
    Write-Host ""
    Write-Host "========================================"
    Write-Host "       BILAN DES TESTS DE TASKFLOW"
    Write-Host "========================================"
    Write-Host "Scenarios disponibles : $($fichiers.Count)"
    Write-Host "Tests reussis : $reussis" -ForegroundColor Green
    Write-Host "Tests echoues : $echoues" -ForegroundColor Red
    Write-Host "Tests ignores : $ignores" -ForegroundColor Yellow
    Write-Host "========================================"

    if ($echoues -gt 0 -or $ignores -gt 0 -or $reussis -eq 0) {
        exit 1
    }

    exit 0
}
finally {

    # Conserver les resultats en cas d'echec
    if ($echoues -gt 0 -or $ignores -gt 0 -or $reussis -eq 0) {
        Write-Host "Resultats conserves dans : $temp"
    }
    else {
        Remove-Item -Path $temp -Recurse -Force
    }
}
