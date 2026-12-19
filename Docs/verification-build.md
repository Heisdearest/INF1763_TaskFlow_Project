# Rapport de vérification de la construction — MP2-11

## Objectif

Vérifier que le projet TaskFlow 1.1.0 se construit avec Maven Wrapper et produit un JAR exécutable portant le nom et la version attendus.

## Environnement et commande

- Système : Windows, PowerShell
- Java requis : JDK 17 ou supérieur
- Version du projet : 1.1.0
- Commande exécutée depuis la racine du dépôt :

```powershell
.\mvnw.cmd clean package
```

## Résultats

| Vérification | Résultat |
| --- | --- |
| Nettoyage et construction Maven | Réussi |
| Compilation selon Java 17 | Réussi |
| JAR exécutable produit | `target\taskflow-1.1.0.jar` |
| Exécution par `java -jar` | `java -jar target\taskflow-1.1.0.jar` |

La construction utilise le Maven Wrapper fourni avec le projet; une installation locale de Maven n'est pas nécessaire. Le JAR ombré inclut les dépendances requises, notamment Apache POI et les bibliothèques de journalisation.

## Conclusion

La construction du livrable TaskFlow 1.1.0 est validée. Le nom du JAR correspond à la version configurée dans `pom.xml` et à la commande de lancement documentée dans le README.

---

# Vérification de la construction 1.2.0 — MP3-15

## Objectif

Vérifier que la version finale TaskFlow 1.2.0 du mini-projet 3 se construit, passe les tests automatisés et produit un JAR exécutable portant le nom attendu par le README et le Dockerfile.

## Environnement et commandes

- Système : Windows 11, PowerShell et Git Bash
- Java : OpenJDK 17.0.17
- Maven Wrapper : Apache Maven 3.9.16
- Version du projet : 1.2.0 (`pom.xml`)
- Branche : `build/MP3-15-version-1.2.0`
- Date : 19 décembre 2026

```powershell
.\mvnw.cmd -B clean verify
.\verification\rejouer.ps1
$env:APP_ENV = "dev"
$env:RAPPORTS_CLE = "cle-fictive-dev"
java -jar target\taskflow-1.2.0.jar
```

La clé utilisée est fictive.

## Résultats

| Vérification | Résultat |
| --- | --- |
| Construction Maven et vérification des prérequis (Java 17, Maven 3.9.16) | Réussi (BUILD SUCCESS) |
| Tests JUnit | 216 exécutés, 0 échec, 0 erreur, 0 ignoré |
| Rapport JaCoCo | Généré (17 classes analysées) |
| JAR exécutable produit | `target\taskflow-1.2.0.jar` |
| Scénarios de non-régression (`rejouer.ps1`) | 10 sur 10 réussis |
| Exécution par `java -jar` (option 10 puis 0) | Menu affiché, résumé envoyé en simulation, fermeture normale |
| Clé `RAPPORTS_CLE` | Affichée masquée (`cle-****`), absente en clair de la sortie et des journaux |

## Conclusion

La construction du livrable TaskFlow 1.2.0 est validée. Le nom du JAR correspond à la version déclarée dans `pom.xml`, à la valeur par défaut `JAR_FILE` du Dockerfile et aux commandes de lancement documentées dans le README.
