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
 