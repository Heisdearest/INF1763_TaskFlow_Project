Journalisation avec SLF4J et Logback (MP2-06)
Responsable : Membre 4
Objectif
Intégrer un système de journalisation permettant de suivre les événements importants de TaskFlow, de détecter les saisies invalides et de faciliter le diagnostic des erreurs.
Dépendances Maven
Dépendance	Version	Rôle
slf4j-api	2.0.17	API de journalisation
logback-classic	1.5.18	Implémentation de SLF4J
logback-core	1.5.18	Dépendance transitive de Logback
Configuration
La configuration de la journalisation est définie dans le fichier src/main/resources/logback.xml.
Les événements sont enregistrés dans le fichier logs/taskflow.log.
Chaque journal contient la date, l'heure, le niveau de gravité, la classe concernée et le message associé.
Niveaux de journalisation
Niveau	Événements enregistrés
INFO	Démarrage, arrêt, chargement et sauvegarde réussis
WARN	Saisie invalide, identifiant inconnu et tâche déjà terminée
ERROR	Échec du chargement ou de la sauvegarde
Confidentialité
Les journaux ne contiennent pas les titres des tâches ni les détails potentiellement sensibles des exceptions.
Les messages de journalisation sont dirigés vers un fichier afin de préserver les affichages habituels de la console.
Le dossier logs/ est exclu du dépôt Git à l'aide du fichier .gitignore.
Compilation et exécution
La compilation et la récupération des dépendances sont effectuées avec Maven Wrapper.
.\mvnw.cmd clean package
.\mvnw.cmd dependency:copy-dependencies
L'application peut ensuite être exécutée avec la commande suivante :
java "-Dfile.encoding=UTF-8" -cp "target/classes;target/dependency/*" taskflow.Main
Les scripts de vérification PowerShell et Bash utilisent également Maven et les dépendances nécessaires à l'exécution de TaskFlow.
 