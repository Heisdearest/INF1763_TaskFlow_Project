# Diagnostics de conception et refactoring

## Diagnostic du code — Membre 1

### Fichier analysé

`src/taskflow/Main.java`

### Objectif de l'analyse

Identifier les défauts de conception dans la classe principale de TaskFlow afin d'améliorer la lisibilité et la maintenabilité du code sans modifier le comportement observable de l'application.

### Défauts de conception identifiés

| ID | Catégorie | Emplacement | Problème constaté | Solution proposée |
|---|---|---|---|---|
| CS-M1-01 | Poor Naming | Variable `chemin` | Nom insuffisamment descriptif. | Renommer en `cheminFichierSauvegarde`. |
| CS-M1-02 | Poor Naming | Variable `gestion` | Nom générique ne précisant pas suffisamment son rôle. | Renommer en `gestionnaireTaches`. |
| CS-M1-03 | Magic String | Méthode `main()` | Chemin du fichier de sauvegarde défini directement dans la méthode. | Introduction d'une constante nommée. |
| CS-M1-04 | Multiple Responsibilities | Méthode `main()` | Regroupement de plusieurs opérations liées au démarrage et au traitement des erreurs. | Extraction éventuelle d'une méthode spécialisée. |

### Refactoring retenu

#### R1 — Rename Variable

Le refactoring consiste à remplacer certains noms de variables par des noms plus explicites :

- `chemin` devient `cheminFichierSauvegarde`.
- `gestion` devient `gestionnaireTaches`.

Cette modification permettra d'améliorer la compréhension du code et de préciser le rôle des variables utilisées dans la classe principale.

### Vérification de non-régression

Après le refactoring R1, les dix scénarios de non-régression seront exécutés avec les scripts PowerShell et Bash afin de vérifier que le comportement observable de l'application reste identique à celui de la version `v1.0.0`.

### Conclusion

L'analyse de la classe `Main` a permis d'identifier plusieurs possibilités d'amélioration de la qualité du code. Le refactoring R1 a été retenu afin d'améliorer la lisibilité des noms de variables sans modifier les fonctionnalités de TaskFlow.

## Diagnostic du code — Membre 2

### Fichier analysé

`src/taskflow/console/MenuConsole.java`

### Objectif de l'analyse

Identifier les défauts de conception présents dans la classe `MenuConsole` afin d'améliorer la lisibilité, la maintenabilité et l'organisation du code, sans modifier le comportement observable de l'application.

### Défauts de conception identifiés

| ID | Catégorie | Emplacement | Problème constaté | Solution proposée |
|---|---|---|---|---|
| CS-M2-01 | Long Method | Méthode `executer()` | Méthode trop longue regroupant l'ensemble des opérations du menu. | Extraction de méthodes spécialisées. |
| CS-M2-02 | Duplicate Code | Options 7 et 0 | Répétition de l'appel à la sauvegarde des tâches. | Centralisation de l'opération de sauvegarde. |
| CS-M2-03 | Magic String | Affichage des tâches | Répétition d'une chaîne de caractères utilisée comme séparateur visuel. | Introduction d'une constante nommée. |
| CS-M2-04 | Poor Naming | Variables `p`, `d` et méthode `id()` | Noms insuffisamment descriptifs. | Utilisation de noms plus explicites. |

### Refactorings retenus

#### R2 — Extract Method

Décomposer la méthode `executer()` en plusieurs méthodes privées spécialisées.

Cette modification permettra de réduire la complexité de la méthode principale, d'améliorer la lisibilité du code et de faciliter sa maintenance.

#### R6 — Introduce Constant

Remplacer la chaîne de caractères utilisée comme séparateur dans l'affichage des tâches par une constante nommée `SEPARATEUR_TACHES`.

Cette modification permettra de centraliser la valeur du séparateur et de faciliter sa maintenance.

### Vérification de non-régression

Après chaque refactoring, les scénarios de non-régression seront exécutés afin de vérifier que les fonctionnalités existantes, les messages affichés et les résultats produits restent identiques à ceux de la version de référence `v1.0.0`.

### Conclusion

L'analyse de la classe `MenuConsole` a permis d'identifier quatre défauts de conception. Deux refactorings ont été retenus en priorité afin d'améliorer la qualité interne du code sans modifier le comportement de TaskFlow.

## Diagnostic du code — Membre 3

### Fichiers analysés

- `src/taskflow/modele/Tache.java`
- `src/taskflow/modele/Priorite.java`
- `src/taskflow/modele/Statut.java`

### Objectif de l'analyse

Identifier les possibilités d'amélioration de la qualité du code dans la couche modèle de TaskFlow sans modifier les règles métier ni le comportement observable de l'application.

### Défauts de conception identifiés

| ID | Catégorie | Emplacement | Problème constaté | Solution proposée |
|---|---|---|---|---|
| CS-M3-01 | Magic Number | Constructeur de `Tache` | Valeur numérique utilisée directement pour valider l'identifiant. | Introduction d'une constante nommée. |
| CS-M3-02 | Duplicate Code | `ajouterEcheance()` et `modifierEcheance()` | Répétition de la vérification d'une échéance nulle. | Centralisation éventuelle de la validation. |
| CS-M3-03 | Duplicate Code | Constructeur et `setPriorite()` | Répétition de la validation de la priorité. | Centralisation éventuelle de la validation. |
| CS-M3-04 | Poor Naming | Attribut `id` | Nom abrégé pouvant être rendu plus descriptif. | Renommage éventuel en `identifiant`. |

### Analyse des énumérations

Les classes `Priorite` et `Statut` utilisent déjà des énumérations permettant de limiter les valeurs autorisées. Aucun défaut de conception significatif n'a été identifié dans ces deux fichiers.

### Refactoring retenu

#### R3 — Introduce Constant

Le refactoring consiste à introduire une constante nommée `IDENTIFIANT_MINIMUM`, dont la valeur est `1`, dans la classe `Tache`.

Cette constante sera utilisée pour vérifier la validité de l'identifiant lors de la création d'une tâche.

La modification permettra de rendre la règle de validation plus explicite sans modifier les identifiants acceptés ni les messages d'erreur.

### Vérification de non-régression

Après le refactoring R3, les dix scénarios de non-régression seront exécutés avec les scripts PowerShell et Bash.

Les règles de validation, les identifiants, les priorités, les statuts et les échéances devront conserver leur comportement initial.

### Conclusion

L'analyse de la couche modèle a permis d'identifier quatre possibilités d'amélioration. Le refactoring R3 a été retenu afin de rendre la règle de validation des identifiants plus explicite et d'améliorer la lisibilité du code sans modifier les fonctionnalités de TaskFlow.

## Diagnostic du code — Membre 4

### Fichiers analysés

- `src/taskflow/service/GestionTaches.java`
- `src/taskflow/service/GestionTachesImpl.java`

### Objectif de l'analyse

Identifier les défauts de conception dans la couche service de TaskFlow afin d'améliorer la séparation des responsabilités, la lisibilité et la maintenabilité du code sans modifier le comportement observable de l'application.

### Défauts de conception identifiés

| ID | Catégorie | Emplacement | Problème constaté | Solution proposée |
|---|---|---|---|---|
| CS-M4-01 | Multiple Responsibilities | `GestionTachesImpl` | La classe assure la gestion des tâches, la validation des données et la génération des identifiants. | Séparation des responsabilités. |
| CS-M4-02 | Duplicate Code | Cinq méthodes de gestion des tâches | Répétition du code de validation des identifiants. | Centralisation de la validation. |
| CS-M4-03 | Magic Number | `ajouterTache()` | Utilisation directe de la valeur 150 pour limiter la longueur du titre. | Introduction d'une constante nommée. |
| CS-M4-04 | Long Method | `remplacerToutes()` | Regroupement de plusieurs opérations de validation et de remplacement des données. | Extraction de méthodes spécialisées. |
| CS-M4-05 | Long Method | `ajouterTache()` | Regroupement des opérations de validation, de nettoyage et de création d'une tâche. | Extraction des opérations de validation. |

### Refactoring retenu

#### R4 — Séparation des responsabilités (Extract Class)

Le refactoring consiste à créer une classe `ValidateurTaches` chargée de centraliser certaines opérations de validation actuellement présentes dans `GestionTachesImpl`.

Cette séparation permettra de :

- Réduire les responsabilités de la classe `GestionTachesImpl`.
- Éliminer la duplication du code de validation des identifiants.
- Centraliser les règles de validation des titres.
- Améliorer la lisibilité et la maintenabilité du code.
- Faciliter les futures évolutions de l'application.

### Vérification de non-régression

Les scénarios de non-régression seront exécutés après le refactoring afin de vérifier que les fonctionnalités, les messages d'erreur, les règles de validation et les résultats de l'application restent identiques à ceux de la version de référence `v1.0.0`.

### Conclusion

L'analyse des fichiers de la couche service a permis d'identifier cinq défauts de conception. Le refactoring R4 a été retenu afin de mieux séparer les responsabilités entre la gestion des tâches et la validation des données, sans modifier le comportement fonctionnel de TaskFlow.
## Diagnostic du code — Membre 5

### Fichiers analysés

- `src/taskflow/stockage/FormatTaches.java`
- `src/taskflow/stockage/SauvegardeTaches.java`
- `src/taskflow/stockage/ChargementTaches.java`

### Objectif de l'analyse

Identifier les défauts de conception présents dans la couche de stockage de TaskFlow afin d'améliorer la lisibilité, la maintenabilité et la réutilisation du code, tout en conservant la compatibilité avec les fichiers de sauvegarde existants.

### Défauts de conception identifiés

| ID | Catégorie | Emplacement | Problème constaté | Solution proposée |
|---|---|---|---|---|
| CS-M5-01 | Duplicate Code | `FormatTaches.java` | Répétition de l'encodage Base64 du titre. | Extraction d'une méthode commune. |
| CS-M5-02 | Magic Number | `FormatTaches.java` | Nombre de champs défini directement dans le code. | Introduction d'une constante. |
| CS-M5-03 | Magic String | `FormatTaches.java` | Séparateur de champs non centralisé. | Introduction d'une constante. |
| CS-M5-04 | Poor Naming | `FormatTaches.java` | Nom de variable `date` peu descriptif. | Renommage en `echeance`. |
| CS-M5-05 | Duplicate Code / Magic String | `SauvegardeTaches.java` et `ChargementTaches.java` | Répétition de l'en-tête du format TF1. | Centralisation dans une constante commune. |
| CS-M5-06 | Long Method | `SauvegardeTaches.java` | Méthode de sauvegarde regroupant plusieurs opérations. | Extraction de méthodes. |
| CS-M5-07 | Multiple Responsibilities | `SauvegardeTaches.java` | Regroupement de la préparation des données et de leur écriture. | Séparation des opérations. |
| CS-M5-08 | Long Method | `ChargementTaches.java` | Méthode de chargement regroupant plusieurs traitements. | Extraction de méthodes spécialisées. |
| CS-M5-09 | Multiple Responsibilities | `ChargementTaches.java` | Regroupement de la lecture, de la validation et de la reconstruction des tâches. | Séparation des opérations. |

### Refactoring retenu

#### R5 — Remove Duplicate Code

Le refactoring consiste à éliminer les duplications identifiées dans la couche de stockage.

Deux modifications sont prévues :

- Extraire l'encodage Base64 du titre dans une méthode commune `encoderTitre()`.
- Centraliser l'en-tête du format de sauvegarde dans une constante `ENTETE` définie dans la classe `FormatTaches`.

Ces modifications permettront de réduire la duplication, de faciliter la maintenance et de garantir une utilisation cohérente du format de sauvegarde.

### Vérification de non-régression

Après le refactoring, les dix scénarios de non-régression seront exécutés avec les scripts PowerShell et Bash.

Une attention particulière sera accordée aux scénarios S07, S08 et S09, qui concernent la sauvegarde, le rechargement des tâches et l'absence du fichier de sauvegarde.

Le format TF1, les données enregistrées, les règles de validation et les messages d'erreur devront rester inchangés.

### Conclusion

L'analyse de la couche de stockage a permis d'identifier neuf points d'amélioration. Le refactoring R5 a été retenu afin d'éliminer les duplications du code sans modifier le comportement observable de TaskFlow ni compromettre la compatibilité des anciennes sauvegardes.

## Bilan collectif du diagnostic

L'analyse collective du code source de TaskFlow a permis de relever 26 points d'amélioration répartis dans six catégories de Code Smells.

Les cinq membres de l'équipe ont participé à l'analyse des différentes couches de l'application.

Six refactorings ont été retenus :

| Référence | Technique | Responsable |
|---|---|---|
| R1 | Rename Variable | Membre 1 |
| R2 | Extract Method | Membre 2 |
| R3 | Introduce Constant | Membre 3 |
| R4 | Extract Class | Membre 4 |
| R5 | Remove Duplicate Code | Membre 5 |
| R6 | Introduce Constant — Refactoring supplémentaire | Membre 2 |

Ces refactorings ont pour objectif d'améliorer la lisibilité, la maintenabilité et l'organisation du code sans modifier le comportement observable de TaskFlow.

Le filet de sécurité établi à partir de la version `v1.0.0` permettra de vérifier l'absence de régression après chaque refactoring.

### R3 — Nommer la borne minimale de l’identifiant

**Membre responsable :** membre 3  
**Fichier :** `src/taskflow/modele/Tache.java`  
**Méthode concernée :** constructeur de `Tache`  
**Technique :** introduction d’une constante nommée.

**Constat avant modification :** la condition `id <= 0` exprime directement la limite de validité de l’identifiant. La borne minimale autorisée n’est pas nommée.

**Modification réalisée :** ajout de la constante :

```java
private static final int IDENTIFIANT_MINIMUM = 1;
```

Condition avant :

```java
if (id <= 0) {
```

Condition après :

```java
if (id < IDENTIFIANT_MINIMUM) {
```

**Bénéfice :** le nom de la constante rend explicite la valeur minimale autorisée pour un identifiant.

**Conservation du comportement :** pour un entier, les deux conditions sont équivalentes. Les identifiants inférieurs à 1 restent refusés avec la même exception et le même message.

**Vérifications effectuées :**
- Compilation réussie.
- Ajout et affichage d’une tâche d’identifiant 1.
- Exécution de `verification/rejouer.ps1` : 10 scénarios réussis, 0 échec et 0 scénario ignoré.

**Traçabilité :** travail R3, branche `refactor/R3-constante-tache`. Le lien vers la pull request sera ajouté après sa création.

## R2 — Extract Method

### Responsable

Membre 2.

### Fichier modifié

`src/taskflow/console/MenuConsole.java`

### Code Smell corrigé

CS-M2-01 — Long Method.

### Problème initial

La méthode `executer()` contenait environ 285 lignes et regroupait l'affichage du menu, la saisie des informations, la gestion des tâches, la sauvegarde et la fermeture de l'application.

Cette organisation rendait le code difficile à lire et à maintenir.

### Code avant refactoring

```java
case "1" -> {
    String titre = demander("Titre : ");
    Priorite p = priorite(true);
    LocalDate d = date(true);

    Tache tache = gestion.ajouterTache(titre, p, d);

    System.out.println(
        "Tâche ajoutée. Identifiant : "
        + tache.getId()
    );
}
```

### Code après refactoring

```java
case "1" -> ajouterTache();
```

La logique est déplacée dans une méthode spécialisée :

```java
private void ajouterTache() {
    String titre = demander("Titre : ");
    Priorite p = priorite(true);
    LocalDate d = date(true);

    Tache tache = gestion.ajouterTache(titre, p, d);

    System.out.println(
        "Tâche ajoutée. Identifiant : "
        + tache.getId()
    );
}
```

### Méthodes extraites

- `afficherMenu()`
- `ajouterTache()`
- `afficherTaches()`
- `terminerTache()`
- `modifierPriorite()`
- `ajouterEcheance()`
- `supprimerEcheance()`
- `sauvegarderTaches()`
- `modifierEcheance()`
- `quitter()`

### Améliorations obtenues

- Réduction de la taille de la méthode `executer()`.
- Meilleure séparation des traitements.
- Amélioration de la lisibilité du code.
- Facilitation de la maintenance et des évolutions futures.
- Conservation des fonctionnalités existantes.

### Résultats des tests de non-régression

| Indicateur | PowerShell | Bash |
|---|---:|---:|
| Scénarios exécutés | 10 | 10 |
| Scénarios réussis | 10 | 10 |
| Scénarios échoués | 0 | 0 |
| Taux de réussite | 100 % | 100 % |

### Conclusion

Le refactoring R2 a permis de décomposer la méthode `executer()` en plusieurs méthodes spécialisées. Les tests de non-régression n'ont révélé aucun changement de comportement dans les scénarios vérifiés.

## R6 — Introduce Constant

### Responsable

Membre 2.

### Fichier modifié

`src/taskflow/console/MenuConsole.java`

### Code Smell corrigé

CS-M2-03 — Magic String.

### Problème initial

La méthode `afficherTaches()` contenait deux occurrences d'une même chaîne de caractères utilisée comme séparateur visuel lors de l'affichage des tâches.

Cette répétition rendait la maintenance moins pratique, puisqu'une modification du séparateur nécessitait une intervention à plusieurs endroits du code.

### Code avant refactoring

```java
System.out.println(
    "--------------------------------------"
);
```

### Code après refactoring

Déclaration d'une constante au niveau de la classe :

```java
private static final String SEPARATEUR_TACHES =
    "--------------------------------------";
```

Utilisation de la constante aux deux emplacements concernés :

```java
System.out.println(SEPARATEUR_TACHES);
```

### Améliorations obtenues

- Élimination de la répétition de la chaîne de caractères.
- Centralisation de la valeur du séparateur.
- Amélioration de la lisibilité du code.
- Simplification de la maintenance.
- Conservation du format d'affichage initial.

### Résultats des tests de non-régression

| Indicateur | PowerShell | Bash |
|---|---:|---:|
| Scénarios exécutés | 10 | 10 |
| Scénarios réussis | 10 | 10 |
| Scénarios échoués | 0 | 0 |
| Taux de réussite | 100 % | 100 % |

### Conclusion

Le refactoring R6 permet de centraliser le séparateur utilisé dans l'affichage des tâches. Cette amélioration facilite la maintenance du code sans modifier les fonctionnalités ni le comportement observable de TaskFlow.
R4 — Extract Class : séparation des responsabilités
Responsable
Membre 4.
Problème identifié
La classe GestionTachesImpl.java regroupait plusieurs responsabilités, notamment la gestion des tâches et la validation des données. La validation des identifiants était également répétée dans plusieurs méthodes.
Cette situation augmentait la duplication du code et compliquait sa maintenance.
Technique de refactoring
Extract Class — Extraction d'une classe spécialisée dans la validation des données.
Fichiers concernés
src/main/java/taskflow/service/GestionTachesImpl.java
src/main/java/taskflow/service/ValidateurTaches.java
Code avant le refactoring
if (id <= 0) {
    throw new IllegalArgumentException(
        "L'identifiant doit être un entier positif."
    );
}
Cette validation était répétée dans cinq méthodes de la classe GestionTachesImpl.
Code après le refactoring
Dans ValidateurTaches.java :
static void validerIdentifiant(int id) {
    if (id <= 0) {
        throw new IllegalArgumentException(
            "L'identifiant doit être un entier positif."
        );
    }
}
Dans GestionTachesImpl.java :
ValidateurTaches.validerIdentifiant(id);
La validation du titre a également été externalisée :
String titreNettoye = ValidateurTaches.validerTitre(titre);
Justification du refactoring
La création de la classe ValidateurTaches permet de séparer les responsabilités de validation et de gestion des tâches.
Cette modification apporte les améliorations suivantes :
Réduction de la duplication du code.
Centralisation des règles de validation.
Amélioration de la lisibilité.
Respect du principe de responsabilité unique.
Simplification de la maintenance du code.
Résultats des tests
Vérification	Résultat
Compilation Maven	BUILD SUCCESS
Tests de non-régression PowerShell	10/10
Tests de non-régression Bash	10/10
Conservation des messages d'erreur	Validée
Conservation des fonctionnalités	Validée
Modification du comportement observable	Aucune
Conclusion
Le refactoring R4 a permis d'améliorer la structure interne du code en séparant les responsabilités de validation et de gestion des tâches.
Les fonctionnalités existantes sont conservées et aucune régression n'a été détectée dans les scénarios exécutés.
