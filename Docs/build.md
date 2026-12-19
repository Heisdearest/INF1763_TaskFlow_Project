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
---

# Mini-projet 3 — Construction et vérification

## 1. Environnement de construction

TaskFlow utilise Maven Wrapper pour garantir la reproductibilité
de la construction du projet.

| Outil | Version |
|---|---|
| Java | 17 ou supérieure |
| Maven | 3.9.16 |
| Maven Enforcer | 3.5.0 |
| Maven Compiler | 3.13.0 |
| Maven Shade | 3.5.1 |
| Maven Surefire | 3.5.2 |
| JUnit | 5.11.4 |
| JaCoCo | 0.8.12 |

L'utilisation de Maven Wrapper garantit la version de Maven
attendue par le projet.

## 2. Actualisation des dépendances Maven

Le mini-projet 3 introduit JUnit 5 pour les tests automatisés.

| Dépendance | Version | Scope |
|---|---|---|
| slf4j-api | 2.0.17 | compile |
| logback-classic | 1.5.18 | runtime |
| poi-ooxml | 5.2.5 | compile |
| log4j-to-slf4j | 2.21.1 | runtime |
| junit-jupiter | 5.11.4 | test |

Le projet contient désormais cinq dépendances directes déclarées
dans le fichier pom.xml.

JUnit est utilisé uniquement pendant les tests et ne constitue
pas une dépendance nécessaire à l'exécution de l'application.

Pour consulter l'arbre actualisé des dépendances :

```powershell
.\mvnw.cmd dependency:tree
```

Pour consulter les détails de résolution des dépendances :

```powershell
.\mvnw.cmd dependency:tree "-Dverbose"
```

## 3. Plugins de vérification

### Maven Surefire

Maven Surefire permet d'exécuter automatiquement les tests
JUnit pendant la phase test du cycle de construction Maven.

### JaCoCo

JaCoCo permet de mesurer la couverture du code par les tests.

Le plugin est configuré pour initialiser son agent avant
l'exécution des tests et générer le rapport pendant la phase verify.

### Maven Shade

Maven Shade permet de produire un JAR exécutable contenant
les dépendances nécessaires au fonctionnement de TaskFlow.

La classe principale est taskflow.Main.

## 4. Commandes de construction

### Windows PowerShell

```powershell
.\mvnw.cmd clean compile
.\mvnw.cmd test
.\mvnw.cmd clean package
.\mvnw.cmd clean verify
```

### Linux ou Git Bash

```bash
./mvnw clean compile
./mvnw test
./mvnw clean package
./mvnw clean verify
```

| Commande | Rôle |
|---|---|
| clean | Supprimer les fichiers générés précédemment |
| compile | Compiler le code source |
| test | Exécuter les tests automatisés |
| package | Construire le JAR exécutable |
| verify | Effectuer les vérifications et générer le rapport JaCoCo |

Une construction réussie se termine par BUILD SUCCESS.

## 5. Configuration externalisée

TaskFlow dispose de trois environnements :

- dev : développement.
- test : tests.
- prod : production.

L'environnement par défaut est dev.

Les fichiers de configuration sont situés dans
src/main/resources/.

- application.properties
- application-dev.properties
- application-test.properties
- application-prod.properties

### Variables d'environnement

| Variable | Description |
|---|---|
| APP_ENV | Environnement sélectionné |
| TASKFLOW_DONNEES | Chemin du fichier de sauvegarde |
| TASKFLOW_EXPORTS | Répertoire des exportations |
| RAPPORTS_URL | Adresse du service de rapports |
| RAPPORTS_CLE | Clé obligatoire du service de rapports |

### Ordre de résolution

1. Propriétés système Java (-D).
2. Variables d'environnement.
3. Propriétés de l'environnement sélectionné.
4. Propriétés communes.

Les informations sensibles ne doivent pas être enregistrées
dans le code source ni dans le dépôt Git.

## 6. Exécution du JAR

Avec la version actuellement déclarée dans pom.xml :

```powershell
$env:APP_ENV = "dev"
$env:RAPPORTS_CLE = "cle-fictive-dev"

java -jar target/taskflow-1.2.0.jar
```

La clé utilisée dans cet exemple est fictive.

Le numéro de version du JAR correspond à celui déclaré
dans pom.xml (1.2.0 pour la livraison finale du mini-projet 3).

## 7. Tests automatisés et couverture

Pour exécuter les tests et générer le rapport de couverture :

```powershell
.\mvnw.cmd clean verify
```

Pour ouvrir le rapport JaCoCo :

```powershell
Start-Process .\target\site\jacoco\index.html
```

### Résultats enregistrés lors de MP3-11

| Indicateur | Résultat |
|---|---:|
| Tests exécutés | 191 |
| Tests réussis | 191 |
| Tests échoués | 0 |
| Erreurs | 0 |
| Tests ignorés | 0 |
| Couverture des instructions | 82 % |
| Couverture des branches | 91 % |
| Construction Maven | BUILD SUCCESS |

Ces résultats correspondent à la campagne de vérification
du 13 décembre 2026.

### Résultats de la version 1.2.0

Validation finale du 19 décembre 2026 sur develop (révision
a9219c5), avec OpenJDK 17.0.17 et Maven 3.9.16 :

| Indicateur | Résultat |
|---|---:|
| Tests exécutés | 216 |
| Tests réussis | 216 |
| Tests échoués | 0 |
| Erreurs | 0 |
| Tests ignorés | 0 |
| Couverture des instructions | 84 % |
| Couverture des branches | 91 % |
| Construction Maven | BUILD SUCCESS |

Les 25 tests supplémentaires portent sur le résumé des
tâches (TF-18).

## 8. Construction Docker

TaskFlow dispose d'un Dockerfile utilisant l'image
eclipse-temurin:17-jre-jammy.

Les polices nécessaires à l'exportation Excel avec Apache POI
sont installées dans l'image.

Le répertoire de travail du conteneur est /app.

### Construction du JAR

```powershell
.\mvnw.cmd clean package
```

### Configuration locale

Créer un fichier .env contenant les paramètres nécessaires.

Exemple de développement :

```text
APP_ENV=dev
RAPPORTS_CLE=cle-fictive-dev
```

Le fichier .env contenant des secrets ne doit pas être versionné.

### Construction de l'image

Le Dockerfile attend par défaut target/taskflow-1.2.0.jar,
ce qui correspond à la version déclarée dans pom.xml :

```powershell
docker compose build
```

Si la version Maven change, préciser le JAR à utiliser :

```powershell
docker compose build --build-arg JAR_FILE=target/taskflow-<version>.jar
```

### Exécution du conteneur

```powershell
docker compose run --rm taskflow
```

### Persistance des données

Docker Compose prévoit les éléments suivants :

| Élément | Destination |
|---|---|
| Volume taskflow-data | /app/data |
| Dossier local exports | /app/exports |

Cette configuration permet de conserver les sauvegardes
et les fichiers exportés après la suppression du conteneur.

## 9. Intégration continue

L'intégration continue doit permettre d'automatiser la
construction et l'exécution des tests du projet.

Le workflow `.github/workflows/ci.yml` est en place : le job
`build` exécute la construction et les tests à chaque push et
à chaque Pull Request vers main ou develop, et le job
`publier` publie l'image Docker dans GHCR après un push sur
main (voir `Docs/livraison.md`).

Son fonctionnement a été constaté lors de la livraison de la
version 1.2.0 : sur main, l'exécution 50454700670 a réussi
les jobs `build` et `publier`.

## 10. Vérifications avant la livraison finale

- Vérifier la version Java.
- Vérifier la version Maven Wrapper.
- Harmoniser la version Maven et le nom du JAR attendu par Docker.
- Exécuter les tests JUnit.
- Générer le rapport JaCoCo.
- Exécuter les scénarios de non-régression.
- Vérifier la compatibilité des anciennes sauvegardes.
- Valider la construction et l'exécution Docker.
- Vérifier le fonctionnement de l'intégration continue.
- Vérifier l'absence de secrets dans le dépôt Git.

Ces vérifications ont été effectuées le 19 décembre 2026 sur
la version 1.2.0. Le nom du JAR attendu par Docker est
harmonisé avec le POM (`target/taskflow-1.2.0.jar`), et seules
des clés fictives figurent dans les fichiers suivis par Git
(`.env` est ignoré). Les résultats sont consignés dans
`Docs/tests-intégration.md` (section 12).

## 11. Conclusion

Le mini-projet 3 améliore la construction et la vérification
de TaskFlow grâce aux tests automatisés, à la mesure de
couverture, à la configuration externalisée et à la
conteneurisation.

Les résultats obtenus lors de MP3-11 confirment le bon
fonctionnement de la construction Maven et des tests exécutés.

La validation finale de la version 1.2.0, effectuée le
19 décembre 2026 après l'intégration de toutes les
contributions, confirme ces résultats : 216 tests réussis,
couverture de 84 % des instructions et de 91 % des branches.