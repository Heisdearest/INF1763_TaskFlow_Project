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
