# Journalisation avec SLF4J et Logback (MP2-06)

**Responsable :** Membre 4

## Objectif

Intégrer un système de journalisation permettant de suivre les événements importants de TaskFlow, de détecter les saisies invalides et de faciliter le diagnostic des erreurs.

## Dépendances Maven

| Dépendance | Version | Rôle |
|---|---|---|
| `slf4j-api` | `2.0.17` | API de journalisation |
| `logback-classic` | `1.5.18` | Implémentation de SLF4J |
| `logback-core` | `1.5.18` | Dépendance transitive de Logback |

## Configuration

La configuration de la journalisation est définie dans le fichier `src/main/resources/logback.xml`.

Les événements sont enregistrés dans le fichier `logs/taskflow.log`.

Chaque journal contient la date, l'heure, le niveau de gravité, la classe concernée et le message associé.

## Niveaux de journalisation

| Niveau | Événements enregistrés |
|---|---|
| `INFO` | Démarrage, arrêt, chargement et sauvegarde réussis |
| `WARN` | Saisie invalide, identifiant inconnu et tâche déjà terminée |
| `ERROR` | Échec du chargement ou de la sauvegarde |

## Confidentialité

Les journaux ne contiennent pas les titres des tâches ni les détails potentiellement sensibles des exceptions.

Les messages de journalisation sont dirigés vers un fichier afin de préserver les affichages habituels de la console.

Le dossier `logs/` est exclu du dépôt Git à l'aide du fichier `.gitignore`.

## Compilation et exécution

La compilation et la récupération des dépendances sont effectuées avec Maven Wrapper :

```powershell
.\mvnw.cmd clean package
.\mvnw.cmd dependency:copy-dependencies
```

### Reproductibilité de la construction

Le plugin Maven Enforcer est exécuté automatiquement pendant le cycle de construction. Il vérifie que Maven est en version 3.9.16, celle fixée par `mvnw`, et que le JDK est en version 17 ou ultérieure, conformément à la cible Java du projet. Une version différente de Maven ou un JDK trop ancien fait échouer le build avec un message explicite avant la compilation.

Utilisez le wrapper pour garantir la version attendue de Maven :

```powershell
.\mvnw.cmd clean package
```

L'application peut ensuite être exécutée avec la commande suivante :

```powershell
java "-Dfile.encoding=UTF-8" -cp "target/classes;target/dependency/*" taskflow.Main
```

Les scripts de vérification PowerShell et Bash utilisent également Maven et les dépendances nécessaires à l'exécution de TaskFlow.

## Gestion des erreurs d'exportation Excel — TF-17

### Responsable

Membre 2.

### Objectif

Renforcer la fiabilité de la fonctionnalité d'exportation Excel en prenant en charge les différentes erreurs susceptibles de survenir pendant la génération et l'enregistrement du fichier.

### Modifications apportées

Deux classes ont été modifiées :

- `ExcelExporter.java` : validation du chemin de destination, vérification des permissions d'écriture, gestion des fichiers temporaires et remplacement du fichier de destination après la génération complète du classeur.
- `MenuConsole.java` : interception des exceptions, affichage de messages d'erreur compréhensibles et journalisation des erreurs.

### Gestion des erreurs

Les situations suivantes sont prises en charge :

- Chemin de destination invalide.
- Dossier de destination inexistant.
- Fichier Excel verrouillé.
- Permissions d'écriture insuffisantes.
- Destination correspondant à un dossier.
- Erreur d'entrée-sortie.
- Exception inattendue pendant l'exportation.

### Protection des données

L'exportation est réalisée dans un fichier temporaire avant le remplacement du fichier de destination. Cette approche réduit le risque d'endommager un fichier Excel existant lorsque la génération du classeur échoue.

Le remplacement atomique est privilégié lorsqu'il est pris en charge par le système de fichiers.

En cas d'échec, une tentative de suppression du fichier temporaire est effectuée. Les tâches enregistrées dans le fichier `data/taches.tf1` ne sont pas modifiées par l'exportation.

### Journalisation

La journalisation repose sur SLF4J et Logback.

| Événement | Niveau |
|---|---|
| Exportation réussie | `INFO` |
| Chemin invalide | `ERROR` |
| Accès refusé | `ERROR` |
| Échec d'écriture | `ERROR` |
| Exception inattendue | `ERROR` |

Les événements sont enregistrés dans le fichier `logs/taskflow.log`, sans inclure les titres des tâches ni les chemins complets des fichiers exportés.

### Dépendances

Aucune nouvelle dépendance Maven n'a été ajoutée pour TF-17. Les bibliothèques Apache POI, SLF4J et Logback déjà intégrées sont utilisées.

### Conclusion

Les modifications apportées permettent de gérer les erreurs d'exportation Excel sans interrompre brutalement l'application. L'utilisateur est informé de l'échec de l'opération et peut continuer à utiliser les autres fonctionnalités de TaskFlow.

## Analyse et gestion des dépendances Maven — MP2-09

### Responsable

Membre 2.

### Objectif

Analyser les dépendances Maven du projet TaskFlow, identifier les dépendances directes et transitives, vérifier les conflits de versions et résoudre l'avertissement Log4j2 généré par Apache POI.

### Commandes utilisées

- `./mvnw.cmd dependency:tree`
- `./mvnw.cmd dependency:tree "-Dverbose"`
- `./mvnw.cmd clean package`

### 1. Dépendances directes

Après la correction, le projet contient quatre dépendances directes.

| Dépendance | Version | Scope | Rôle |
|---|---|---|---|
| slf4j-api | 2.0.17 | compile | Interface de journalisation |
| logback-classic | 1.5.18 | runtime | Implémentation de la journalisation |
| poi-ooxml | 5.2.5 | compile | Exportation des fichiers Excel |
| log4j-to-slf4j | 2.21.1 | runtime | Redirection des messages Log4j2 vers SLF4J |

### 2. Dépendances transitives

Les dépendances transitives sont automatiquement récupérées par Maven à partir des dépendances directes.

| Dépendance | Version | Scope | Rôle |
|---|---|---|---|
| logback-core | 1.5.18 | runtime | Fonctionnement interne de Logback |
| poi | 5.2.5 | compile | Manipulation des documents Office |
| poi-ooxml-lite | 5.2.5 | compile | Schémas OOXML |
| commons-codec | 1.16.0 | compile | Encodage et décodage |
| commons-math3 | 3.6.1 | compile | Opérations mathématiques |
| commons-io | 2.15.0 | compile | Gestion des entrées-sorties |
| SparseBitSet | 1.3 | compile | Gestion optimisée des ensembles de bits |
| xmlbeans | 5.2.0 | compile | Manipulation des données XML |
| commons-compress | 1.25.0 | compile | Compression et décompression |
| curvesapi | 1.08 | compile | Gestion des courbes graphiques |
| log4j-api | 2.21.1 | compile | Interface de journalisation Log4j2 |
| commons-collections4 | 4.4 | compile | Manipulation des collections Java |

Le projet contient donc quatre dépendances directes et douze dépendances transitives distinctes, soit seize dépendances retenues.

### 3. Rôle de SLF4J

SLF4J fournit une interface commune de journalisation qui permet de séparer le code de l'application de l'implémentation du système de journalisation.

TaskFlow utilise SLF4J pour produire les messages INFO, WARN et ERROR. Logback assure leur enregistrement dans le fichier `logs/taskflow.log`.

Cette séparation facilite la maintenance et limite le couplage entre l'application et le système de journalisation.

### 4. Problème identifié

Lors de l'exportation Excel avec Apache POI, l'avertissement suivant apparaissait dans la console :

`ERROR StatusLogger Log4j2 could not find a logging implementation.`

Apache POI utilise l'interface Log4j2, tandis que TaskFlow utilise SLF4J et Logback.

L'absence d'un mécanisme de redirection entre ces systèmes provoquait cet avertissement.

### 5. Solution apportée

La dépendance `log4j-to-slf4j`, version 2.21.1, a été ajoutée au fichier `pom.xml` avec le scope runtime.

Cette dépendance redirige les messages Log4j2 vers SLF4J, puis vers Logback.

La version 2.21.1 a été choisie afin de correspondre à la version de `log4j-api` présente dans l'arbre des dépendances.

Aucune implémentation Log4j2 supplémentaire n'a été ajoutée.

### 6. Gestion des conflits de versions

L'analyse détaillée de l'arbre des dépendances a révélé un conflit entre deux versions de SLF4J :

- Version 1.7.36 demandée par log4j-to-slf4j.
- Version 2.0.17 déclarée directement dans TaskFlow.

Maven a retenu la version 2.0.17 et écarté la version 1.7.36.

Les dépendances identiques présentes plusieurs fois dans l'arbre sont également éliminées par Maven.

Les tests fonctionnels effectués après cette résolution ont confirmé le fonctionnement de l'application et de l'exportation Excel.

### 7. Résultats des vérifications

| Vérification | Résultat |
|---|---|
| Génération de l'arbre des dépendances | Réussi |
| Identification des dépendances directes | Réussi |
| Identification des dépendances transitives | Réussi |
| Résolution du conflit de versions SLF4J | Réussi |
| Compilation Maven | BUILD SUCCESS |
| Exécution du fichier JAR | Réussi |
| Exportation Excel | Réussi |
| Suppression de l'avertissement Log4j2 | Réussi |
| Journalisation dans taskflow.log | Réussi |
| Tests de non-régression PowerShell | Réussi — 10/10 |
| Tests de non-régression Bash | Réussi — 10/10 |
| Compatibilité des anciennes données | Réussi — Compatibilité validée |

### 8. Conclusion

L'analyse des dépendances Maven a permis de mieux comprendre les bibliothèques utilisées par TaskFlow et leurs relations.

L'ajout du pont log4j-to-slf4j a permis de supprimer l'avertissement Log4j2 tout en conservant SLF4J et Logback comme système central de journalisation.

La compilation et les tests fonctionnels ont confirmé le bon fonctionnement de cette solution.