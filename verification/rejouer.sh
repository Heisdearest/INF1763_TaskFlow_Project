#!/usr/bin/env bash

set -euo pipefail

# 1. Determiner les chemins du projet
verification="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
projet="$(dirname "$verification")"

scenarios="$verification/scenarios"
references="$verification/references"
donnees="$verification/donnees"

# 2. Creer un environnement temporaire
temp="$(mktemp -d)"
classes="$temp/classes"

mkdir -p "$classes"

reussis=0
echoues=0
ignores=0
total=0

# Conserver les resultats en cas d'echec
nettoyer() {
    local statut=$?

    if [ "$statut" -eq 0 ]; then
        rm -rf "$temp"
    else
        echo "Resultats conserves dans : $temp"
    fi
}

trap nettoyer EXIT

# 3. Compiler TaskFlow
echo "Compilation de TaskFlow..."

sources=()

while IFS= read -r -d '' fichier; do
    sources+=("$fichier")
done < <(find "$projet/src" -type f -name "*.java" -print0)

if [ "${#sources[@]}" -eq 0 ]; then
    echo "Aucun fichier Java trouve."
    exit 1
fi

if ! javac -encoding UTF-8 -d "$classes" "${sources[@]}"; then
    echo "Echec de la compilation."
    exit 1
fi

echo "Compilation reussie."

# 4. Fonction de comparaison
comparer() {
    diff -u --strip-trailing-cr "$1" "$2"
}

# 5. Recuperer automatiquement les scenarios
shopt -s nullglob

for scenario in "$scenarios"/S*.txt; do

    nom="$(basename "$scenario")"

    if [[ ! "$nom" =~ ^(S[0-9]+)- ]]; then
        continue
    fi

    id="${BASH_REMATCH[1]}"
    total=$((total + 1))

    reference=$(find "$references" -maxdepth 1 -type f -name "$id-*.txt" -print -quit)
    dossierTest="$temp/$id"
    sortie="$dossierTest/sortie.txt"

    echo ""
    echo "Execution du scenario $id..."

    # 6. Verifier la presence de la reference
    if [ ! -f "$reference" ]; then
        echo "$id : IGNORE - Reference absente"
        ignores=$((ignores + 1))
        continue
    fi

    # 7. Creer un environnement independant
    mkdir -p "$dossierTest"

    # 8. Preparer les donnees initiales
    fixture="$donnees/$id-taches.tf1"

    if [ -f "$fixture" ]; then

        mkdir -p "$dossierTest/data"

        cp "$fixture" "$dossierTest/data/taches.tf1"

    elif [ "$id" = "S08" ]; then

        echo "$id : ECHEC - Donnees initiales absentes"
        echoues=$((echoues + 1))
        continue

    fi

    # 9. Executer le scenario
    if ! (
        cd "$dossierTest"

        java -Dfile.encoding=UTF-8 \
            -cp "$classes" taskflow.Main \
            < "$scenario" > "$sortie" 2>&1
    ); then

        echo "$id : ECHEC - Erreur d'execution"
        echoues=$((echoues + 1))
        continue

    fi

    # 10. Comparer les sorties console
    identiques=true

    if ! comparer "$reference" "$sortie"; then
        identiques=false
    fi

    # 11. Verifier le fichier sauvegarde pour S07
    if [ "$id" = "S07" ]; then

        sauvegarde="$dossierTest/data/taches.tf1"
        sauvegardeReference="$donnees/S08-taches.tf1"

        if [ -f "$sauvegarde" ] && \
           [ -f "$sauvegardeReference" ]; then

            if ! comparer "$sauvegardeReference" "$sauvegarde"; then
                identiques=false
            fi

        else
            identiques=false
        fi

    fi

    # 12. Afficher le resultat
    if [ "$identiques" = true ]; then

        echo "$id : REUSSI"
        reussis=$((reussis + 1))

    else

        echo "$id : ECHEC - Difference detectee"
        echo "Reference : $reference"
        echo "Sortie obtenue : $sortie"

        echoues=$((echoues + 1))

    fi

done

# 13. Afficher le bilan final
echo ""
echo "========================================"
echo "       BILAN DES TESTS DE TASKFLOW"
echo "========================================"
echo "Scenarios disponibles : $total"
echo "Tests reussis : $reussis"
echo "Tests echoues : $echoues"
echo "Tests ignores : $ignores"
echo "========================================"

if [ "$echoues" -gt 0 ] || \
   [ "$ignores" -gt 0 ] || \
   [ "$reussis" -eq 0 ]; then
    exit 1
fi

exit 0