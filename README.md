# INF1763 — TaskFlow

## 1. Présentation du projet

TaskFlow est une application de gestion des tâches développée en Java
dans le cadre du cours INF1763 — Techniques et outils professionnels
de développement logiciel.

Le projet est réalisé par une équipe de cinq membres selon une
démarche de développement collaboratif reposant sur des itérations,
un backlog de récits utilisateurs et l'utilisation de Git et GitHub.

L'application fonctionne en mode console et permet de gérer,
sauvegarder, recharger et exporter les tâches au format Excel.

Les trois mini-projets permettent progressivement d'améliorer
les fonctionnalités, la qualité du code, la reproductibilité de
la construction, les tests automatisés et le déploiement.

## 2. Fonctionnalités

TaskFlow propose les fonctionnalités suivantes :

- Ajouter une tâche.
- Afficher les tâches enregistrées.
- Consulter une liste vide.
- Marquer une tâche comme terminée.
- Modifier la priorité d'une tâche.
- Ajouter une date d'échéance.
- Modifier une date d'échéance.
- Supprimer une date d'échéance.
- Sauvegarder les tâches dans un fichier.
- Recharger automatiquement les tâches au démarrage.
- Démarrer en l'absence d'un fichier de sauvegarde.
- Détecter les fichiers de sauvegarde invalides.
- Gérer les erreurs de sauvegarde.
- Garantir l'unicité des identifiants.
- Exporter les tâches au format Excel (.xlsx).
- Gérer les erreurs d'exportation.
- Quitter proprement l'application.
- Configurer l'application selon différents environnements.
- Journaliser les événements de l'application.

## 3. Technologies et outils utilisés

| Technologie | Version ou description |
|---|---|
| Java | 17 ou supérieure |
| Visual Studio Code | Environnement de développement |
| Git | Gestion des versions |
| GitHub | Développement collaboratif |
| GitHub Projects | Gestion du backlog |
| Maven Wrapper | Maven 3.9.16 |
| Maven Surefire | 3.5.2 |
| JUnit | 5.11.4 |
| JaCoCo | 0.8.12 |
| Apache POI | 5.2.5 |
| SLF4J | 2.0.17 |
| Logback | 1.5.18 |
| Docker | Conteneurisation |
| Docker Compose | Configuration des conteneurs |

## 4. Organisation du projet

```text
INF1763_TaskFlow_Project/
├── .mvn/
├── data/
├── Docs/
├── src/
│   ├── main/
│   │   ├── java/taskflow/
│   │   │   ├── configuration/
│   │   │   ├── console/
│   │   │   ├── export/
│   │   │   ├── modele/
│   │   │   ├── service/
│   │   │   ├── stockage/
│   │   │   └── Main.java
│   │   └── resources/
│   │       ├── application.properties
│   │       ├── application-dev.properties
│   │       ├── application-test.properties
│   │       ├── application-prod.properties
│   │       └── logback.xml
│   └── test/java/taskflow/
├── verification/
│   ├── scenarios/
│   ├── references/
│   ├── donnees/
│   ├── rejouer.ps1
│   ├── rejouer.sh
│   ├── retour-arriere.ps1
│   └── verifier-compatibilite.ps1
├── Dockerfile
├── compose.yaml
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```

## 5. Prérequis

Pour compiler et exécuter TaskFlow, il faut disposer :

- D'un JDK Java 17 ou supérieur.
- De Git.
- D'un terminal PowerShell, Bash ou Git Bash.
- D'une connexion Internet lors de la première construction.

Docker et Docker Compose sont nécessaires uniquement pour
l'exécution de l'application dans un conteneur.

Maven Wrapper est intégré au projet. Une installation locale
de Maven n'est donc pas nécessaire.

## 6. Installation

Cloner le dépôt :

```powershell
git clone https://github.com/Heisdearest/INF1763_TaskFlow_Project.git
```

Accéder au dossier du projet :

```powershell
Set-Location INF1763_TaskFlow_Project
```

## 7. Construction du projet

### Sous Windows

```powershell
.\mvnw.cmd clean package
```

### Sous Linux ou Git Bash

```bash
./mvnw clean package
```

Une construction réussie se termine par le message :

```text
BUILD SUCCESS
```

Le JAR exécutable est généré dans le dossier `target/`.

Avec la version actuellement déclarée dans le fichier `pom.xml`,
le fichier généré est :

```text
target/taskflow-1.2.0.jar
```

## 8. Configuration de l'application

TaskFlow utilise une configuration externalisée permettant
d'adapter son fonctionnement à différents environnements.

### 8.1. Environnements disponibles

| Environnement | Utilisation |
|---|---|
| dev | Développement |
| test | Exécution des tests |
| prod | Production |

L'environnement par défaut est `dev`.

### 8.2. Fichiers de configuration

Les fichiers de configuration sont situés dans
`src/main/resources/`.

- application.properties
- application-dev.properties
- application-test.properties
- application-prod.properties

### 8.3. Variables d'environnement

| Variable | Description |
|---|---|
| APP_ENV | Environnement d'exécution |
| TASKFLOW_DONNEES | Chemin du fichier de sauvegarde |
| TASKFLOW_EXPORTS | Répertoire des exportations Excel |
| RAPPORTS_URL | Adresse du service de rapports |
| RAPPORTS_CLE | Clé obligatoire du service de rapports |

### 8.4. Ordre de priorité

Les paramètres sont résolus selon l'ordre suivant :

1. Propriétés système Java (-D).
2. Variables d'environnement.
3. Fichier de configuration de l'environnement.
4. Fichier de configuration commun.

### 8.5. Protection des secrets

Les clés et autres informations sensibles ne doivent pas être
enregistrées dans le code source ni dans le dépôt Git.

La variable `RAPPORTS_CLE` doit être renseignée avant le
démarrage de l'application.

Les valeurs utilisées dans les exemples de test sont fictives.

## 9. Exécution de l'application

### Sous Windows PowerShell

```powershell
$env:APP_ENV = "dev"
$env:RAPPORTS_CLE = "cle-fictive-dev"

java -jar target/taskflow-1.2.0.jar
```

### Sous Linux ou Git Bash

```bash
export APP_ENV=dev
export RAPPORTS_CLE=cle-fictive-dev

java -jar target/taskflow-1.2.0.jar
```

### Menu principal

| Option | Fonctionnalité |
|---|---|
| 1 | Ajouter une tâche |
| 2 | Afficher les tâches |
| 3 | Terminer une tâche |
| 4 | Modifier la priorité |
| 5 | Ajouter une échéance |
| 6 | Supprimer une échéance |
| 7 | Sauvegarder les tâches |
| 8 | Modifier une échéance |
| 9 | Exporter vers Excel |
| 10 | Envoyer un résumé des tâches |
| 0 | Quitter |

Les priorités disponibles sont Basse, Normale et Élevée.

Les dates d'échéance utilisent le format AAAA-MM-JJ.

Lors de la fermeture, l'utilisateur peut choisir de sauvegarder
les tâches ou de quitter sans sauvegarder.

## 10. Sauvegarde et exportation des données

### 10.1. Sauvegarde

Par défaut, les tâches sont sauvegardées dans :

```text
data/taches.tf1
```

Le fichier utilise le format TF1 et l'encodage UTF-8.

Chaque tâche contient :

- Un identifiant unique.
- Un titre encodé en Base64 UTF-8.
- Une priorité.
- Une échéance facultative.
- Un statut.

Les identifiants dupliqués sont refusés lors de la sauvegarde.

Si le fichier est absent, l'application démarre avec une liste
vide. Si le fichier est invalide, le démarrage est interrompu
afin de protéger les données existantes.

Le chemin de sauvegarde peut être personnalisé avec la variable
`TASKFLOW_DONNEES`.

### 10.2. Exportation Excel

L'option 9 permet d'exporter les tâches dans un fichier Excel.

Le nom proposé par défaut est `taches.xlsx`.

Le répertoire d'exportation est configurable avec la variable
`TASKFLOW_EXPORTS`. Sa valeur par défaut est `exports`.

Les erreurs d'exportation sont signalées sans interrompre
le fonctionnement du menu.

### 10.3. Résumé des tâches

L'option 10 calcule un résumé de l'avancement :

- le nombre de tâches à faire ;
- le nombre de tâches terminées ;
- le nombre de tâches en retard (à faire, avec une échéance
  antérieure à la date du jour) ;
- le nombre total de tâches.

Le résumé est ensuite envoyé au service de rapports de
l'environnement courant (`RAPPORTS_URL`). L'envoi est simulé :
aucun appel réseau n'est effectué. L'application affiche
l'adresse du service, le contenu JSON qui serait transmis et
la clé `RAPPORTS_CLE` masquée (quatre premiers caractères
suivis de `****`, par exemple `cle-****`).

Le calcul ne modifie aucune tâche. Une liste vide produit un
résumé dont tous les compteurs valent 0.

## 11. Journalisation

TaskFlow utilise SLF4J et Logback pour enregistrer les
événements de l'application.

Les principaux niveaux utilisés sont :

- INFO : opérations normales.
- WARN : avertissements et saisies invalides.
- ERROR : erreurs de fonctionnement.

Les journaux facilitent le diagnostic des anomalies et le
suivi du comportement de l'application.

La configuration de la journalisation est définie dans
`src/main/resources/logback.xml`.

## 12. Tests automatisés

Les tests automatisés sont réalisés avec JUnit 5.

Ils permettent de vérifier les comportements normaux,
les cas particuliers et les situations d'erreur.

### 12.1. Exécution des tests

Sous Windows :

```powershell
.\mvnw.cmd test
```

Sous Linux ou Git Bash :

```bash
./mvnw test
```

### 12.2. Construction et vérification complète

```powershell
.\mvnw.cmd clean verify
```

### 12.3. Résultats de MP3-11

Les résultats enregistrés le 13 décembre 2026 sont les suivants :

| Indicateur | Résultat |
|---|---:|
| Tests exécutés | 191 |
| Tests réussis | 191 |
| Tests échoués | 0 |
| Erreurs | 0 |
| Tests ignorés | 0 |
| Taux de réussite | 100 % |

La construction Maven s'est terminée avec le message
`BUILD SUCCESS`.

Ces résultats correspondent à la campagne de vérification
de MP3-11. Ils sont conservés comme historique ; les
résultats de la version finale figurent à la section 12.4.

### 12.4. Résultats de la version 1.2.0

Les résultats enregistrés le 19 décembre 2026 sur develop
(révision a9219c5, version 1.2.0) sont les suivants :

| Indicateur | Résultat |
|---|---:|
| Tests exécutés | 216 |
| Tests réussis | 216 |
| Tests échoués | 0 |
| Erreurs | 0 |
| Tests ignorés | 0 |
| Taux de réussite | 100 % |

Les 25 tests ajoutés depuis MP3-11 portent sur le résumé
des tâches (TF-18). La construction Maven s'est terminée
avec le message `BUILD SUCCESS`.

## 13. Couverture du code

JaCoCo permet de mesurer la couverture du code par les
tests automatisés.

Pour générer le rapport :

```powershell
.\mvnw.cmd clean verify
```

Pour ouvrir le rapport sous Windows :

```powershell
Start-Process .\target\site\jacoco\index.html
```

Le rapport est disponible dans :

```text
target/site/jacoco/index.html
```

### Résultats de MP3-11

| Indicateur | Avant | Après |
|---|---:|---:|
| Couverture des instructions | 55 % | 82 % |
| Couverture des branches | 64 % | 91 % |

L'amélioration concerne principalement le menu console,
la classe Main et la configuration de l'application.

### Résultats de la version 1.2.0

| Indicateur | MP3-11 | Version 1.2.0 |
|---|---:|---:|
| Couverture des instructions | 82 % | 84 % |
| Couverture des branches | 91 % | 91 % |

Mesure du 19 décembre 2026 (révision a9219c5) : 17 classes,
2 103 instructions couvertes sur 2 489 et 206 branches
couvertes sur 224.

## 14. Tests de non-régression

Les scénarios de non-régression permettent de vérifier
la conservation du comportement observable de TaskFlow.

La version de référence est TaskFlow v1.0.0.

### Sous Windows PowerShell

```powershell
.\verification\rejouer.ps1
```

### Sous Linux ou Git Bash

```bash
bash verification/rejouer.sh
```

### Scénarios vérifiés

| Scénario | Fonctionnalité |
|---|---|
| S01 | Ajouter une tâche |
| S02 | Afficher les tâches |
| S03 | Terminer une tâche |
| S04 | Modifier la priorité |
| S05 | Gérer une échéance |
| S06 | Supprimer une échéance |
| S07 | Sauvegarder les tâches |
| S08 | Recharger les tâches |
| S09 | Gérer un fichier absent |
| S10 | Gérer une saisie invalide |

Lors de MP3-11, les dix scénarios PowerShell ont été
exécutés avec succès.

Le 19 décembre 2026, sur la version 1.2.0, les dix scénarios
ont été réussis sous PowerShell comme sous Git Bash
(10/10 dans les deux cas).

Les résultats détaillés et les éventuelles réserves de
validation sont disponibles dans `Docs/verification.md`.

## 15. Compatibilité des anciennes sauvegardes

TaskFlow conserve la compatibilité avec les anciennes
sauvegardes au format TF1 testées.

Le script suivant permet de vérifier cette compatibilité :

```powershell
.\verification\verifier-compatibilite.ps1
```

Les vérifications portent notamment sur :

- Le chargement des anciennes tâches.
- La conservation des identifiants.
- L'ajout de nouvelles tâches.
- La sauvegarde et le rechargement.
- L'intégrité des données de référence.

Le test de compatibilité réalisé dans le cadre de MP3-11
a été validé. Il a été rejoué le 19 décembre 2026 sur la
version 1.2.0 : 18 contrôles réussis, compatibilité validée.

## 16. Conteneurisation avec Docker

Le projet contient un Dockerfile et un fichier compose.yaml
permettant de préparer l'exécution de TaskFlow dans un
conteneur Docker.

L'image utilise Java 17 et les polices nécessaires
à l'exportation Excel avec Apache POI.

### 16.1. Configuration

Créer un fichier `.env` local contenant les paramètres
nécessaires à l'exécution.

Exemple pour le développement :

```text
APP_ENV=dev
RAPPORTS_CLE=cle-fictive-dev
```

Le fichier `.env` contenant des secrets ne doit pas être
versionné.

### 16.2. Construction

Construire le JAR avec Maven :

```powershell
.\mvnw.cmd clean package
```

Le nom du JAR doit correspondre à celui attendu par le
Dockerfile. Par défaut, le Dockerfile attend
`target/taskflow-1.2.0.jar`, ce qui correspond à la version
déclarée dans `pom.xml` :

```powershell
docker compose build
```

Si la version Maven change, il faut préciser le fichier
à utiliser :

```powershell
docker compose build --build-arg JAR_FILE=target/taskflow-<version>.jar
```

### 16.3. Exécution

```powershell
docker compose run --rm taskflow
```

### 16.4. Persistance des données

Docker Compose utilise :

- Un volume nommé `taskflow-data` pour les sauvegardes.
- Le dossier local `exports` pour les exportations Excel.

La validation finale de la conteneurisation doit être
confirmée après l'intégration des contributions de l'équipe.

### 16.5. Image publiée dans GHCR

À chaque push sur `main`, après la réussite du job `build`,
le job `publier` du pipeline construit l'image à partir du JAR
testé et la publie dans GitHub Container Registry :

```text
ghcr.io/heisdearest/taskflow
```

Chaque image reçoit les étiquettes `sha-<commit>` (traçable),
la version Maven et `latest`. Pour utiliser une version précise
plutôt que la dernière publiée, il suffit d'indiquer son étiquette,
par exemple `ghcr.io/heisdearest/taskflow:1.2.0`.

```bash
docker pull ghcr.io/heisdearest/taskflow:latest
docker run -it --rm -e APP_ENV=prod -e RAPPORTS_CLE="$RAPPORTS_CLE" \
  -v taskflow-data:/app/data ghcr.io/heisdearest/taskflow:latest
```

Le mécanisme de publication et le retour arrière sont décrits
dans [livraison.md](./Docs/livraison.md). Le retour arrière entre
deux images publiées se vérifie avec le script suivant (Docker requis) :

```powershell
.\verification\retour-arriere.ps1
```

## 17. Organisation du développement

Le développement de TaskFlow repose sur une démarche
collaborative et itérative.

Les principaux outils utilisés sont :

- Le backlog des récits utilisateurs.
- Les issues GitHub.
- GitHub Projects.
- Les branches de fonctionnalités.
- Les commits.
- Les Pull Requests.
- Les revues de code.
- La Definition of Done.

La branche `develop` est utilisée pour l'intégration des
contributions.

La branche `main` est destinée à recevoir les versions
finales validées.

## 18. Documentation

Les documents techniques sont regroupés dans le dossier
[Docs](./Docs/).

| Document | Description |
|---|---|
| [Organisation.md](./Docs/Organisation.md) | Organisation de l'équipe |
| [Architecture.md](./Docs/Architecture.md) | Architecture technique |
| [Règles de collaboration.md](./Docs/Règles%20de%20collaboration.md) | Règles de collaboration et DoD |
| [iteration-1.md](./Docs/iteration-1.md) | Bilan de la première itération |
| [iteration-2.md](./Docs/iteration-2.md) | Bilan de la deuxième itération |
| [refactoring.md](./Docs/refactoring.md) | Travaux de refactoring |
| [build.md](./Docs/build.md) | Construction du projet |
| [verification-build.md](./Docs/verification-build.md) | Vérification de la construction |
| [tests-intégration.md](./Docs/tests-int%C3%A9gration.md) | Tests d'intégration |
| [verification.md](./Docs/verification.md) | Résultats détaillés des vérifications |
| [securite.md](./Docs/securite.md) | Gestion des secrets et protection de `main` |
| [livraison.md](./Docs/livraison.md) | Livraison continue dans GHCR et retour arrière |

## 19. Équipe de développement

Le projet est réalisé par une équipe de cinq membres :

- Dedji Nonteponjesu Ayedjo Dearest.
- Nkeng Mandes Louis.
- Tazo Penawo Ducret Wilfrid.
- Ngondy Loïc Vianney.
- Mopi Foning Miguel Landry.

Les responsabilités sont définies dans le backlog et les
documents d'organisation du projet.

## 20. Conclusion

TaskFlow permet de mettre en pratique les techniques et
outils professionnels de développement logiciel.

Les différents mini-projets ont permis d'améliorer
progressivement l'application, notamment grâce à la
construction Maven, au refactoring, à la journalisation,
aux tests automatisés, à la configuration externalisée
et à la conteneurisation.

Les tests automatisés et les scénarios de non-régression
contribuent à maintenir la qualité du code et à vérifier
la stabilité des fonctionnalités existantes.