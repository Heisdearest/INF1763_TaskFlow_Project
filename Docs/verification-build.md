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