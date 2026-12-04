# INF1763 — Mini-projet 1 : TaskFlow

## 1. Présentation du projet

TaskFlow est une application de gestion des tâches développée en Java dans le cadre du cours INF1763.

Le projet a été réalisé par une équipe de cinq membres selon une démarche de développement collaboratif reposant sur des itérations, un backlog de récits utilisateurs et l'utilisation de Git et GitHub.

L'application fonctionne en mode console et permet à l'utilisateur de créer, consulter et gérer ses tâches, ainsi que de sauvegarder et de recharger ses données.

## 2. Fonctionnalités

TaskFlow propose les fonctionnalités suivantes :

- Ajouter une tâche.
- Afficher les tâches enregistrées.
- Afficher un message lorsque la liste est vide.
- Marquer une tâche comme terminée.
- Modifier la priorité d'une tâche.
- Ajouter une date d'échéance.
- Modifier une date d'échéance.
- Supprimer une date d'échéance.
- Sauvegarder les tâches dans un fichier.
- Recharger automatiquement les tâches au démarrage.
- Démarrer lorsqu'aucun fichier de sauvegarde n'existe.
- Détecter les fichiers de sauvegarde invalides.
- Gérer les erreurs de sauvegarde.
- Garantir l'unicité des identifiants après chargement.
- Exporter toutes les tâches vers un fichier Excel (.xlsx).
- Quitter correctement l'application.

Ces fonctionnalités correspondent aux récits utilisateurs TF-01 à TF-16.

## 3. Technologies utilisées

- **Langage :** Java 17 ou version ultérieure
- **Environnement de développement :** Visual Studio Code
- **Gestion de versions :** Git
- **Plateforme collaborative :** GitHub
- **Suivi du travail :** GitHub Projects
- **Interface utilisateur :** Console
- **Construction :** Apache Maven (Maven Wrapper intégré)
- **Exportation Excel :** Apache POI
- **Journalisation :** SLF4J

## 4. Organisation du projet

Le code source est organisé en plusieurs composantes :

- [`src/main/java/taskflow/Main.java`](./src/main/java/taskflow/Main.java) : point d'entrée de l'application.
- [`src/main/java/taskflow/modele/`](./src/main/java/taskflow/modele/) : représentation des tâches, des priorités et des statuts.
- [`src/main/java/taskflow/service/`](./src/main/java/taskflow/service/) : logique de gestion des tâches.
- [`src/main/java/taskflow/stockage/`](./src/main/java/taskflow/stockage/) : sauvegarde et chargement des données.
- [`src/main/java/taskflow/console/`](./src/main/java/taskflow/console/) : interface utilisateur en mode console.
- [`src/main/java/taskflow/export/`](./src/main/java/taskflow/export/) : exportation des tâches vers Excel.
- [`pom.xml`](./pom.xml) : configuration Maven (dépendances et construction).

## 5. Prérequis

Pour compiler et exécuter TaskFlow, il faut disposer :

- JDK Java 17 ou supérieur.
- D'un terminal PowerShell sous Windows pour utiliser les commandes ci-dessous.
- De Git pour récupérer le dépôt.

Visual Studio Code est recommandé, mais il n'est pas obligatoire pour compiler et exécuter l'application.

## 6. Installation

Cloner le dépôt :

```powershell
git clone https://github.com/Heisdearest/INF1763_TaskFlow_Project.git
```

Accéder au dossier du projet :

```powershell
Set-Location INF1763_TaskFlow_Project
```

## 7. Compilation

La compilation se fait avec Maven, grâce au Maven Wrapper intégré
(aucune installation de Maven n'est nécessaire). Depuis la racine du projet :

```powershell
.\mvnw.cmd clean compile
```

Une compilation réussie se termine par le message `BUILD SUCCESS`.
Les classes générées sont placées dans le dossier `target/`.

## 8. Exécution

Depuis la racine du projet, démarrer l'application avec :

```powershell
.\mvnw.cmd compile exec:java "-Dexec.mainClass=taskflow.Main"
```

Le menu principal de TaskFlow apparaît dans la console. L'utilisateur peut
ensuite choisir une option pour effectuer les opérations proposées.
(Un JAR exécutable peut aussi être construit : voir la section
« Construction du projet avec Maven ».)

## 9. Sauvegarde des données

L'application lit et écrit les tâches dans `data\taches.tf1`, chemin relatif au répertoire courant depuis lequel elle est démarrée. Depuis la racine du projet, cela correspond à `.\data\taches.tf1`.

Le fichier utilise le format de sauvegarde `TF1`, encodé en UTF-8. Chaque ligne de tâche contient l'identifiant, le titre encodé en Base64 UTF-8, la priorité, l'échéance éventuellement vide et le statut.

Si le fichier n'existe pas, l'application démarre avec une liste vide. Si le fichier est illisible ou mal formé, le démarrage est interrompu afin de protéger les données. Une sauvegarde manuelle ou acceptée à la fermeture remplace le fichier de données; faites-en une copie avant les essais si vous souhaitez préserver son contenu.

Pour exécuter TaskFlow sans utiliser le fichier de données du dépôt, lancez-le depuis un répertoire temporaire :

$jar = (Resolve-Path .\target\taskflow-1.1.0-SNAPSHOT.jar).Path
$testDir = Join-Path $env:TEMP ("taskflow-run-" + [guid]::NewGuid().ToString("N"))
New-Item -ItemType Directory -Path $testDir | Out-Null
Push-Location $testDir
try {
    java -jar $jar
}
finally {
    Pop-Location
}

## 10. Organisation du développement

Le projet a été organisé en deux itérations :

**Itération 1 — Du 14 au 17 octobre 2026**

Développement des fonctionnalités principales de gestion des tâches et des mécanismes de sauvegarde et de chargement.

**Itération 2 — Du 18 au 21 octobre 2026**

Finalisation des fonctionnalités, gestion des cas particuliers et préparation de la validation finale.

Le backlog comprend 16 récits utilisateurs répartis entre les cinq membres de l'équipe.

Le développement collaboratif a utilisé des branches de fonctionnalités, des commits et des Pull Requests. La branche `develop` a servi à l'intégration des fonctionnalités, tandis que `main` est destinée à contenir la version finale validée.

## 11. Tests et validation

Une campagne finale de tests fonctionnels et d'intégration a été réalisée pour vérifier les récits utilisateurs TF-01 à TF-16.

**Résultats :**

- Nombre total de tests : 16.
- Tests réussis : 16.
- Tests échoués : 0.
- Taux de réussite : 100 %.
- Corrections nécessaires après les tests : 0.

Les résultats détaillés sont disponibles dans [`Docs/tests-intégration.md`](./Docs/tests-intégration.md) et [`Docs/verification.md`](./Docs/verification.md).

## 12. Documentation

Les documents du projet sont regroupés dans le dossier [`Docs/`](./Docs/) :

- [`Organisation.md`](./Docs/Organisation.md) : organisation de l'équipe et backlog.
- [`Règles de collaboration.md`](./Docs/Règles%20de%20collaboration.md) : règles de collaboration et Definition of Done.
- [`Architecture.md`](./Docs/Architecture.md) : architecture technique.
- [`iteration-1.md`](./Docs/iteration-1.md) : bilan de la première itération.
- [`iteration-2.md`](./Docs/iteration-2.md) : bilan de la deuxième itération.
- [`tests-intégration.md`](./Docs/tests-int%C3%A9gration.md) : rapport des tests.
- [`verification.md`](./Docs/verification.md) : résultats détaillés des vérifications.

## 13. Équipe de développement

Le projet a été réalisé par une équipe de cinq membres. Les responsabilités de chaque membre et les récits utilisateurs qui lui ont été attribués sont présentés dans [`Docs/Organisation.md`](./Docs/Organisation.md).

## 14. Conclusion

Le mini-projet TaskFlow a permis de mettre en pratique les principes du développement collaboratif, de la gestion des versions et de l'organisation agile du travail.

Les fonctionnalités développées ont été validées par une campagne de 16 tests fonctionnels et d'intégration, tous réussis.

L'application constitue une solution simple de gestion des tâches en mode console et illustre l'utilisation de Java, Git et GitHub dans le cadre d'un projet réalisé en équipe.

## Construction du projet avec Maven

Le projet TaskFlow utilise Apache Maven pour automatiser la compilation et la construction de l'application.

### Prérequis

- JDK Java 16 ou supérieur.
- Git.
- Une connexion Internet lors de la première compilation.

L'installation locale de Maven n'est pas nécessaire grâce au Maven Wrapper intégré au projet.

### Maven Wrapper

Le Maven Wrapper garantit l'utilisation de la même version de Maven (3.9.16) par tous les membres de l'équipe.

Les fichiers suivants sont intégrés au dépôt :

- `mvnw` : script pour Linux, macOS et Git Bash.
- `mvnw.cmd` : script pour Windows.
- `.mvn/wrapper/maven-wrapper.properties` : configuration du Wrapper.

### Commandes de compilation

Sous Git Bash, Linux ou macOS :

```bash
./mvnw clean compile
```

Sous Windows (CMD) :

```cmd
mvnw.cmd clean compile
```

### Construction du fichier JAR

```bash
./mvnw clean package
```

Le fichier JAR généré est disponible dans le dossier `target/`.

### Vérification de la version de Maven

```bash
./mvnw -version
```

Une construction réussie se termine par le message `BUILD SUCCESS`.