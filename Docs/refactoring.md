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