Diagnostic du code — Membre 4
Fichiers analysés
src/taskflow/service/GestionTaches.java
src/taskflow/service/GestionTachesImpl.java
Objectif de l'analyse
Identifier les défauts de conception dans la couche service de TaskFlow afin d'améliorer la séparation des responsabilités, la lisibilité et la maintenabilité du code sans modifier le comportement observable de l'application.
Défauts de conception identifiés
ID	Catégorie	Emplacement	Problème constaté	Solution proposée
CS-M4-01	Multiple Responsibilities	GestionTachesImpl	La classe assure la gestion des tâches, la validation des données et la génération des identifiants.	Séparation des responsabilités.
CS-M4-02	Duplicate Code	Cinq méthodes de gestion des tâches	Répétition du code de validation des identifiants.	Centralisation de la validation.
CS-M4-03	Magic Number	ajouterTache()	Utilisation directe de la valeur 150 pour limiter la longueur du titre.	Introduction d'une constante nommée.
CS-M4-04	Long Method	remplacerToutes()	Regroupement de plusieurs opérations de validation et de remplacement des données.	Extraction de méthodes spécialisées.
CS-M4-05	Long Method	ajouterTache()	Regroupement des opérations de validation, de nettoyage et de création d'une tâche.	Extraction des opérations de validation.
Refactoring retenu
R4 — Séparation des responsabilités (Extract Class)
Le refactoring consiste à créer une classe ValidateurTaches chargée de centraliser certaines opérations de validation actuellement présentes dans GestionTachesImpl.
Cette séparation permettra de :
Réduire les responsabilités de la classe GestionTachesImpl.
Éliminer la duplication du code de validation des identifiants.
Centraliser les règles de validation des titres.
Améliorer la lisibilité et la maintenabilité du code.
Faciliter les futures évolutions de l'application.
Vérification de non-régression
Les scénarios de non-régression seront exécutés après le refactoring afin de vérifier que les fonctionnalités, les messages d'erreur, les règles de validation et les résultats de l'application restent identiques à ceux de la version de référence v1.0.0.
Conclusion
L'analyse des fichiers de la couche service a permis d'identifier cinq défauts de conception. Le refactoring R4 a été retenu afin de mieux séparer les responsabilités entre la gestion des tâches et la validation des données, sans modifier le comportement fonctionnel de TaskFlow.