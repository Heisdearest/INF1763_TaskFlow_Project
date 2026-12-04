# INF1763 — TaskFlow 1.1.0

## 1. Présentation du projet

TaskFlow est une application de gestion des tâches développée en Java dans le cadre du cours INF1763.

Le projet a été réalisé par une équipe de cinq membres selon une démarche de développement collaboratif reposant sur des itérations, un backlog de récits utilisateurs et l'utilisation de Git et GitHub.

TaskFlow est une application Java 17 de gestion des tâches en mode console. Elle permet de gérer les tâches, de les sauvegarder et de les recharger, et d'exporter la liste au format Excel (`.xlsx`). La version livrable documentée ici est **1.1.0**.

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

- **Langage :** Java 17 ou version ultérieure (JDK requis)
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
- [`src/main/resources/`](./src/main/resources/) : configuration de l'application, dont la journalisation.
- [`data/`](./data/) : fichier de sauvegarde par défaut.
- [`Docs/`](./Docs/) : architecture, organisation, bilans d'itération et rapports de vérification.
- [`verification/`](./verification/) : scripts, scénarios et données de vérification.
- [`pom.xml`](./pom.xml) : configuration Maven (dépendances et construction).

## 5. Prérequis

Pour compiler et exécuter TaskFlow, il faut disposer :

- JDK Java 17 ou supérieur.
- D'un terminal PowerShell sous Windows pour utiliser les commandes ci-dessous.
- D'une connexion Internet lors de la première construction, pour télécharger Maven et les dépendances.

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

## 7. Construction

Depuis la racine du projet, construisez le JAR exécutable avec le Maven Wrapper intégré (aucune installation locale de Maven n'est nécessaire) :

```powershell
.\mvnw.cmd clean package
```

Une construction réussie se termine par `BUILD SUCCESS`. Le fichier exécutable produit est `target\taskflow-1.1.0.jar`.

## 8. Exécution

Lancez l'application depuis la racine du projet :

```powershell
java -jar target\taskflow-1.1.0.jar
```

Le menu principal apparaît dans la console. Les options permettent d'ajouter une tâche (1), d'afficher les tâches (2), de terminer une tâche (3), de modifier sa priorité (4), d'ajouter (5), retirer (6) ou modifier (8) une échéance, de sauvegarder (7), d'exporter vers Excel (9), ou de quitter (0). Les priorités acceptées sont `Basse`, `Normale` et `Élevée`; les échéances utilisent le format `AAAA-MM-JJ`. En quittant, répondez `O` pour sauvegarder avant la fermeture ou `N` pour quitter sans sauvegarder.

L'export Excel demande un nom de fichier; la valeur par défaut est `taches.xlsx`. Le fichier `.xlsx` est créé dans le répertoire courant.

## 9. Sauvegarde des données

L'application lit et écrit les tâches dans `data\taches.tf1`, chemin relatif au répertoire courant depuis lequel elle est démarrée. Depuis la racine du projet, cela correspond à `.\data\taches.tf1`.

Le fichier utilise le format de sauvegarde `TF1`, encodé en UTF-8. Chaque ligne de tâche contient l'identifiant, le titre encodé en Base64 UTF-8, la priorité, l'échéance éventuellement vide et le statut.

Si le fichier n'existe pas, l'application démarre avec une liste vide. Si le fichier est illisible ou mal formé, le démarrage est interrompu afin de protéger les données. Une sauvegarde manuelle ou acceptée à la fermeture remplace le fichier de données; faites-en une copie avant les essais si vous souhaitez préserver son contenu.

Pour exécuter TaskFlow sans utiliser le fichier de données du dépôt, lancez-le depuis un répertoire temporaire :

```powershell
$jar = (Resolve-Path .\target\taskflow-1.1.0.jar).Path
$testDir = Join-Path $env:TEMP ("taskflow-run-" + [guid]::NewGuid().ToString("N"))
New-Item -ItemType Directory -Path $testDir | Out-Null
Push-Location $testDir
try {
    java -jar $jar
}
finally {
    Pop-Location
}
```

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

Les résultats détaillés sont disponibles dans [`Docs/tests-intégration.md`](./Docs/tests-intégration.md), [`Docs/verification.md`](./Docs/verification.md) et le rapport de construction MP2-11 [`Docs/verification-build.md`](./Docs/verification-build.md).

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

Le projet a été réalisé par une équipe de cinq membres : Dedji Nonteponjesu Ayedjo Dearest, Nkeng Mandes Louis, Tazo Penawo Ducret Wilfrid, Ngondy Loïc Vianney et Mopi Foning Miguel Landry. Les responsabilités et les récits attribués à chacun sont présentés dans [`Docs/Organisation.md`](./Docs/Organisation.md).

## 14. Conclusion

Le mini-projet TaskFlow a permis de mettre en pratique les principes du développement collaboratif, de la gestion des versions et de l'organisation agile du travail.

Les fonctionnalités développées ont été validées par une campagne de 16 tests fonctionnels et d'intégration, tous réussis.

L'application constitue une solution simple de gestion des tâches en mode console et illustre l'utilisation de Java, Git et GitHub dans le cadre d'un projet réalisé en équipe.

## Construction du projet avec Maven

Le projet utilise Apache Maven via Maven Wrapper. Sous Windows, construisez puis lancez la version 1.1.0 avec les commandes des sections 7 et 8. Pour les scripts Unix, utilisez `./mvnw clean package`, puis `java -jar target/taskflow-1.1.0.jar`.