# Résultats des vérifications

## Sommaire

- [Tests fonctionnels TF-01 à TF-16](#tests-fonctionnels-tf-01-à-tf-16)
- [Mini-projet 2](#mini-projet-2--filet-de-sécurité-et-tests-de-non-régression)
- [Mini-projet 3](#mini-projet-3--tests-automatisés-et-vérifications)

## Tests fonctionnels TF-01 à TF-16

## TF-01 — Ajouter une tâche
- **Date** : 2026-10-19
- **Composants vérifiés** : GestionTachesImpl.ajouterTache, option d'ajout de MenuConsole
- **Méthode** : scénarios exécutés sur le service et le menu avec un programme de vérification Java temporaire; aucune donnée du projet n'a été modifiée.

### Scénario normal — ajout d'une tâche
- Étapes : ajouter une tâche avec un titre entouré d'espaces, sans priorité fournie; vérifier son identifiant, son titre, sa priorité par défaut et son statut. Ajouter une deuxième tâche et vérifier l'unicité des identifiants. Réaliser aussi un ajout depuis le menu, puis afficher la tâche.
- Résultat attendu : le titre est nettoyé, l'identifiant est unique, la priorité par défaut est NORMALE, le statut initial est A_FAIRE et le menu confirme puis affiche la tâche ajoutée.
- Résultat obtenu : conforme.
- Statut : Réussi.

### Scénario d'erreur — titre vide ou composé d'espaces
- Étapes : tenter un ajout avec un titre vide, puis un titre composé uniquement d'espaces; vérifier que la liste reste inchangée et que le prochain ajout reçoit l'identifiant suivant disponible.
- Résultat attendu : les deux ajouts sont refusés avec IllegalArgumentException, aucune tâche invalide n'est créée et aucun identifiant n'est consommé.
- Résultat obtenu : conforme.
- Statut : Réussi.

## TF-02 — Afficher toutes les tâches
- **Date** : 2026-10-19
- **Composant vérifié** : option d'affichage de MenuConsole
- **Méthode** : menu exécuté avec deux tâches préchargées en mémoire et saisie simulée; aucune sauvegarde n'a été déclenchée.

### Scénario normal — afficher plusieurs tâches
- Étapes : créer deux tâches avec des priorités différentes et afficher la liste depuis le menu.
- Résultat attendu : la liste présente les deux identifiants et les deux titres dans l'ordre d'insertion, affiche un total de deux tâches et ne signale pas que la liste est vide.
- Résultat obtenu : conforme.
- Statut : Réussi.

## TF-03 — Consulter une liste vide
- **Date** : 2026-10-19
- **Composants vérifiés** : GestionTachesImpl.obtenirToutesLesTaches, option d'affichage de MenuConsole
- **Méthode** : nouvelle gestion vide consultée dans le service et depuis le menu; aucune sauvegarde n'a été déclenchée.

### Scénario normal — consulter la liste vide
- Étapes : vérifier qu'une nouvelle gestion ne contient aucune tâche, puis choisir l'affichage des tâches dans le menu.
- Résultat attendu : la liste est vide; le menu l'indique et invite l'utilisateur à choisir l'option 1 pour ajouter une tâche, sans afficher de tableau ni de décompte.
- Résultat obtenu : conforme.
- Statut : Réussi.
### Résultat global TF-01 à TF-03

Compilation de toutes les sources Java et du programme temporaire réussie. Les 22 assertions comportementales ont réussi.

## TF-04 — Marquer une tâche comme terminée
- **Date** : 2026-10-19
- **Composant vérifié** : GestionTachesImpl.terminerTache
- **Méthode** : scénarios exécutés sur le service avec un programme de vérification Java temporaire; aucune donnée du projet n'a été modifiée.

### Scénario normal — terminer une tâche
- Étapes : créer une tâche, vérifier son statut initial, appeler terminerTache avec son identifiant, puis vérifier son statut et le résultat de l'appel.
- Résultat attendu : la tâche passe de A_FAIRE à TERMINEE et l'appel retourne true.
- Résultat obtenu : conforme; la tâche est passée à TERMINEE et l'appel a retourné true.
- Statut : Réussi.

### Cas particulier — terminer une tâche déjà terminée
- Étapes : rappeler terminerTache avec l'identifiant de la tâche déjà terminée.
- Résultat attendu : l'appel retourne false et le statut reste TERMINEE.
- Résultat obtenu : conforme.
- Statut : Réussi.

### Scénario d'erreur — identifiants non positifs
- Étapes : appeler terminerTache avec 0, puis avec -1; vérifier le type et le message des exceptions, ainsi que le statut d'une autre tâche.
- Résultat attendu : chaque appel lève IllegalArgumentException avec un message indiquant que l'identifiant doit être positif; aucune tâche n'est modifiée.
- Résultat obtenu : conforme pour les deux valeurs; l'autre tâche est restée A_FAIRE.
- Statut : Réussi.

### Scénario d'erreur — identifiant positif inconnu
- Étapes : appeler terminerTache avec 999, qui ne correspond à aucune tâche; vérifier l'exception et le statut des tâches existantes.
- Résultat attendu : IllegalArgumentException signale l'identifiant inconnu et les tâches existantes restent inchangées.
- Résultat obtenu : conforme.
- Statut : Réussi.
### Résultat global

Compilation des sources Java et du programme temporaire réussie. Les 11 assertions comportementales ont réussi; aucune régression n'a été observée sur le retour false d'une tâche déjà terminée ni sur les données existantes après une erreur.

## TF-05 — Modifier la priorité d'une tâche
- **Date** : 2026-10-19
- **Composant vérifié** : GestionTachesImpl.modifierPriorite
- **Méthode** : scénarios exécutés sur le service avec un programme de vérification Java temporaire.

### Scénarios normaux et d'erreur
- Étapes : modifier la priorité d'une tâche existante; répéter avec la même priorité; essayer les identifiants 0, -1 et 999, puis une priorité nulle; vérifier l'état de la tâche après les erreurs.
- Résultat attendu : une priorité valide est appliquée; les identifiants invalides/inconnus et la priorité nulle sont rejetés; les erreurs ne modifient pas la priorité courante.
- Résultat obtenu : conforme.
- Statut : Réussi — 7 assertions.

## TF-06 — Ajouter une échéance
- **Date** : 2026-10-19
- **Composants vérifiés** : GestionTachesImpl.ajouterEcheance, option 5 de MenuConsole
- **Méthode** : tests du service et du parcours console avec des tâches et fichiers temporaires.

### Scénarios normaux et d'erreur
- Étapes : ajouter une date valide à une tâche sans échéance par le service et par le menu; essayer une échéance dupliquée, une date nulle et un identifiant non positif.
- Résultat attendu : la date est enregistrée; les entrées invalides ou une seconde échéance sont refusées sans effacer la date existante; le menu confirme l'ajout.
- Résultat obtenu : conforme.
- Statut : Réussi — 6 assertions (5 service et 1 console).

## TF-07 — Modifier une échéance
- **Date** : 2026-10-19
- **Composants vérifiés** : GestionTachesImpl.modifierEcheance, affichage des options de MenuConsole
- **Méthode** : tests du service et inspection automatisée du menu imprimé.

### Scénario de service
- Étapes : modifier l'échéance d'une tâche qui en possède déjà une; essayer une date nulle puis modifier une tâche sans échéance; vérifier que l'état reste inchangé après refus.
- Résultat attendu : la nouvelle date valide est appliquée; les cas invalides sont rejetés sans modification.
- Résultat obtenu : conforme — 4 assertions de service.
- Statut : Réussi pour le service.

### Vérification d'accessibilité dans le menu
- Étapes : démarrer le menu, sélectionner l'option 8, saisir l'identifiant d'une tâche ayant déjà une échéance, saisir une nouvelle date, puis afficher la liste.
- Résultat attendu : le menu affiche une option de modification identifiable; la nouvelle date est enregistrée, confirmée et visible dans la liste.
- Résultat obtenu : conforme après ajout de « 8 - Modifier une échéance » au menu et renommage de l'option 5 en « Ajouter une échéance ».
- Statut : Réussi — 4 assertions couvrant la visibilité de l'option, le message de confirmation, l'affichage de la nouvelle date et la valeur conservée par la tâche.

## TF-08 — Supprimer une échéance
- **Date** : 2026-10-19
- **Composants vérifiés** : GestionTachesImpl.supprimerEcheance, option 6 de MenuConsole
- **Méthode** : tests du service et du parcours console.

### Scénarios normaux et d'erreur
- Étapes : supprimer une échéance existante, répéter la suppression, essayer les identifiants 0 et 999, puis vérifier que la tâche est toujours présente; exécuter aussi l'action depuis le menu.
- Résultat attendu : la première suppression retourne vrai et retire la date; la suivante retourne faux; les identifiants invalides/inconnus sont signalés; le menu confirme la suppression et la tâche reste présente.
- Résultat obtenu : conforme.
- Statut : Réussi — 7 assertions (6 service et 1 console).

## TF-09 — Sauvegarder les tâches
- **Date** : 2026-10-19
- **Composants vérifiés** : SauvegardeTaches, ChargementTaches, option 7 de MenuConsole
- **Méthode** : sauvegardes et rechargements réalisés dans des répertoires temporaires.

### Scénario normal
- Étapes : sauvegarder deux tâches dans un chemin imbriqué inexistant; recharger le fichier et comparer les identifiants, titres, priorités, échéances et statuts; sauvegarder ensuite une tâche seule; vérifier également l'action de sauvegarde du menu.
- Résultat attendu : les répertoires et le fichier sont créés, les données TF1 sont fidèles et une sauvegarde suivante remplace l'ancien contenu.
- Résultat obtenu : conforme.
- Statut : Réussi — 6 assertions (5 stockage et 1 console).

## TF-13 — Signaler un échec de sauvegarde
- **Date** : 2026-10-19
- **Composants vérifiés** : SauvegardeTaches, option 7 de MenuConsole
- **Méthode** : destination configurée comme un répertoire existant afin de provoquer un échec d'écriture; scénario également exécuté via le menu.

### Scénario d'erreur
- Étapes : tenter une sauvegarde vers le répertoire; vérifier le signalement d'erreur, l'absence de message de succès, puis ajouter une tâche dans la même session.
- Résultat attendu : une IOException est remontée par le stockage; le menu indique l'échec sans annoncer un succès; les données en mémoire restent disponibles et le menu continue.
- Résultat obtenu : conforme.
- Statut : Réussi — 5 assertions.

## TF-14 — Ajouter une tâche après rechargement sans conflit d'identifiant
- **Date** : 2026-10-19
- **Composants vérifiés** : ChargementTaches, GestionTachesImpl.remplacerToutes, GestionTachesImpl.ajouterTache
- **Méthode** : sauvegarder deux tâches dont le plus grand identifiant vaut 8, charger le fichier dans une nouvelle gestion, puis créer une tâche.

### Scénario normal
- Étapes : recharger les tâches et ajouter une nouvelle tâche; vérifier l'identifiant attribué et la conservation des tâches rechargées.
- Résultat attendu : la nouvelle tâche reçoit l'identifiant 9 et aucune tâche existante n'est remplacée.
- Résultat obtenu : conforme.
- Statut : Réussi — 2 assertions.
Réserve de revue
La PR #26 est fusionnée, mais sa description porte sur des « données simulées » et non sur le récit TF-14 du backlog; aucune revue d'un autre membre n'est enregistrée dans GitHub pour cette PR. La vérification fonctionnelle réussit, mais les critères de revue et de traçabilité doivent être clarifiés avant de déclarer le récit terminé.
### Résultat global TF-05 à TF-14

Compilation de toutes les sources Java et des programmes de vérification réussie. 28 assertions ont été exécutées pour les scénarios TF-06 à TF-14, puis 3 assertions supplémentaires ont validé les parcours console TF-06, TF-08 et TF-09. Après correction du menu TF-07, 4 assertions supplémentaires ont validé le parcours de modification d'échéance.

## TF-15 — Quitter proprement l'application
- **Date** : 2026-10-19
- **Composant vérifié** : option 0 de MenuConsole
- **Méthode** : parcours console testé avec saisie simulée et destinations temporaires.

### Scénarios normaux et d'erreur
- Étapes : quitter sans sauvegarder; accepter une sauvegarde avant de quitter; provoquer une erreur de sauvegarde, vérifier que la fermeture est annulée, puis choisir de quitter sans sauvegarder.
- Résultat attendu : le choix explicite « non » quitte sans créer de fichier; « oui » sauvegarde avant de quitter; un échec de sauvegarde empêche la fermeture et permet à l'utilisateur de choisir à nouveau.
- Résultat obtenu : conforme.
- Statut : Réussi — 3 assertions.

## TF-10 — Recharger les tâches au démarrage
- **Date** : 2026-10-19
- **Composants vérifiés** : Main, ChargementTaches, GestionTachesImpl.remplacerToutes

### Scénario normal — fichier valide
- Étapes : créer un fichier TF1 valide dans un répertoire temporaire, lancer l'application depuis ce répertoire, afficher les tâches, puis quitter sans sauvegarder.
- Résultat attendu : l'application démarre et affiche la tâche précédemment enregistrée.
- Résultat obtenu : conforme; code de sortie 0 et tâche affichée.
- Statut : Réussi.

## TF-11 — Démarrer sans fichier de données
- **Date** : 2026-10-19
- **Composants vérifiés** : Main, ChargementTaches, TestFichierAbsent

### Scénario normal — première utilisation
- Étapes : lancer l'application depuis un répertoire temporaire sans data/taches.tf1, afficher la liste, quitter sans sauvegarder; exécuter aussi TestFichierAbsent.
- Résultat attendu : le chargement retourne une liste vide, l'application démarre et le menu indique qu'aucune tâche n'est enregistrée.
- Résultat obtenu : conforme; code de sortie 0, message de liste vide affiché et test autonome réussi.
- Statut : Réussi.

## TF-12 — Gérer un fichier illisible ou mal formé
- **Date** : 2026-10-19
- **Composants vérifiés** : Main, ChargementTaches, FormatTaches, TestFichierInvalide
### Scénarios d'erreur

- Étapes : vérifier un en-tête inconnu, une ligne de tâche corrompue, un fichier vide, des identifiants dupliqués, un fichier encodé en UTF-8 invalide et un lancement avec des données corrompues.
- Résultat attendu : chaque format invalide est rejeté; au démarrage, l'application signale l'erreur, retourne un code de sortie non nul et ne modifie pas le fichier.
- Résultat obtenu : conforme; les erreurs de chargement sont détectées, le démarrage invalide retourne le code 1 et les octets des fichiers d'origine restent identiques. Le fichier UTF-8 invalide est également rejeté. TestFichierInvalide a réussi ses trois cas.
- Statut : Réussi.

### Revalidation intégrée TF-01 à TF-16
- **Date** : 2026-12-04
- **Méthode** : compilation de toutes les sources Java dans un répertoire temporaire, puis exécution d'un banc d'intégration temporaire couvrant les scénarios normaux, erreurs pertinentes, parcours console, stockage, démarrage et export Excel. Aucun fichier généré n'a été ajouté au dépôt.
- Compilation : réussie avec javac -encoding UTF-8.
- Banc d'intégration : 37 assertions réussies pour TF-01 à TF-15, complété par le test TF-16. Les scénarios comprennent notamment les validations des entrées, la modification et la suppression d'échéances, les opérations de stockage, le chargement au démarrage, l'absence de fichier, la préservation d'un fichier corrompu, la continuité des identifiants et les deux choix de sauvegarde à la fermeture.
- Export Excel : toutes les tâches sont exportées dans un fichier .xlsx à cinq colonnes, les échéances absentes restent des cellules vides, et les erreurs liées à un fichier ouvert ou inaccessible sont signalées correctement.
- Programmes autonomes : TestFichierAbsent, TestFichierInvalide (en-tête, ligne corrompue et fichier vide) et TestErreurSauvegarde : tous réussis.
- Revue documentaire des PR #30 à #33 : elles sont fusionnées dans develop et ont reçu des commentaires de membres de l'équipe. TF-07 a également fait l'objet de la revue visuelle demandée.
- Suivi DoD : TF-14 est indiqué « Terminé » dans le backlog à la demande de l'équipe. Les assertions fonctionnelles sont réussies et la PR #26 est fusionnée; toutefois, cette PR porte sur des données simulées et aucune revue traçable spécifiquement liée à TF-14 n'a pu être confirmée.

# Mini-projet 2 — Filet de sécurité et tests de non-régression

### Objectif
Le filet de sécurité a pour objectif de vérifier que les refactorings réalisés dans le cadre du mini-projet 2 ne modifient pas le comportement observable de TaskFlow.

La version de référence utilisée est TaskFlow v1.0.0, correspondant à la version du mini-projet 1.

### Organisation des fichiers
- verification/scenarios/ : fichiers contenant les saisies utilisateur.
- verification/references/ : sorties de référence générées à partir de TaskFlow v1.0.0.
- verification/donnees/ : données initiales nécessaires à certains scénarios.
- verification/rejouer.ps1 : script de vérification sous Windows PowerShell.
- verification/rejouer.sh : script de vérification sous Bash.

### Scénarios de non-régression
| ID | Fonctionnalité testée | Responsable | Résultat attendu |
| --- | --- | --- | --- |
| S01 | Ajouter une tâche | Membre 1 | Tâche ajoutée correctement |
| S02 | Afficher les tâches | Membre 1 | Affichage correct de la liste |
| S03 | Terminer une tâche | Membre 2 | Statut modifié |
| S04 | Modifier la priorité | Membre 2 | Priorité modifiée |
| S05 | Gérer une échéance | Membre 3 | Échéance ajoutée et modifiée |
| S06 | Supprimer une échéance | Membre 3 | Échéance supprimée |
| S07 | Sauvegarder les tâches | Membre 4 | Fichier TF1 généré |
| S08 | Recharger les tâches | Membre 4 | Données restaurées et identifiants uniques |
| S09 | Fichier absent | Membre 5 | Démarrage correct sans fichier |
| S10 | Saisie invalide | Membre 5 | Erreur correctement gérée |

### Méthode de vérification
Les scénarios sont exécutés dans des environnements indépendants afin d'éviter toute interférence entre les tests.

Les sorties de référence sont obtenues à partir de l'exécution réelle de TaskFlow v1.0.0.

Le script PowerShell compile la version actuelle de l'application, exécute les scénarios disponibles et compare les résultats obtenus aux sorties de référence.

### Exécution des tests
Sous Windows PowerShell :

```powershell
.\verification\rejouer.ps1
```

Sous Linux ou Git Bash :

```bash
bash verification/rejouer.sh
```

### Critères de validation
- Compilation réussie.
- Exécution correcte des scénarios.
- Absence d'erreurs inattendues.
- Correspondance entre les sorties obtenues et les sorties de référence, selon les règles de comparaison documentées.
- Conservation du comportement initial de TaskFlow.

### Bilan des vérifications
Les dix scénarios de non-régression ont été exécutés avec les scripts PowerShell et Bash. Les résultats obtenus ont été comparés aux sorties de référence générées à partir de la version v1.0.0.
| Scénario | Fonctionnalité vérifiée | PowerShell | Bash |
| --- | --- | --- | --- |
| S01 | Ajout d'une tâche | PASS | PASS |
| S02 | Affichage des tâches | PASS | PASS |
| S03 | Terminaison d'une tâche | PASS | PASS |
| S04 | Modification de la priorité | PASS | PASS |
| S05 | Gestion des échéances | PASS | PASS |
| S06 | Suppression d'une échéance | PASS | PASS |
| S07 | Sauvegarde des tâches | PASS | PASS |
| S08 | Rechargement des tâches | PASS | PASS |
| S09 | Absence du fichier de sauvegarde | PASS | PASS |
| S10 | Gestion des saisies invalides | PASS | PASS |

### Synthèse des résultats
| Indicateur | PowerShell | Bash |
| --- | --- | --- |
| Scénarios exécutés | 10 | 10 |
| Scénarios réussis | 10 | 10 |
| Scénarios échoués | 0 | 0 |
| Scénarios ignorés | 0 | 0 |
| Taux de réussite | 100 % | 100 % |

Aucune régression n'a été détectée dans les comportements couverts par les dix scénarios.

### Conclusion
Le filet de sécurité de TaskFlow a été mis en place et validé avec succès. Les dix scénarios de non-régression sont reproductibles grâce aux scripts PowerShell et Bash.

Cette vérification constitue une base de référence pour les prochains refactorings. Après chaque modification du code, les scénarios seront exécutés afin de vérifier la conservation du comportement observable de l'application.

# Vérification de la compatibilité des anciennes données
Responsable
Membre 2.
Issue associée

## MP2-05 — Vérification de la compatibilité des anciennes données.

### Objectif
Vérifier que la migration de TaskFlow vers Maven ne compromet pas la compatibilité avec les fichiers de sauvegarde de la version v1.0.0.

### Méthodologie
Les vérifications ont été réalisées dans un environnement temporaire isolé afin de protéger les données originales de l'application.

Les opérations suivantes ont été effectuées :
- Compilation du projet avec Maven Wrapper.
- Chargement des anciennes données au format TF1.
- Affichage des tâches existantes.
- Ajout d'une nouvelle tâche.
- Modification de la priorité d'une ancienne tâche.
- Sauvegarde et rechargement des données.
- Vérification de l'intégrité du fichier de référence.
- Exécution des scénarios de non-régression.

### Automatisation
Un script PowerShell a été créé :

verification/verifier-compatibilite.ps1

Ce script permet d'automatiser la compilation Maven, le chargement des anciennes données, l'ajout d'une tâche, la sauvegarde, le rechargement et la vérification de l'intégrité des données.

La modification de la priorité d'une ancienne tâche a été vérifiée manuellement.
Commandes d'exécution
.\mvnw.cmd clean package
.\verification\verifier-compatibilite.ps1
.\verification\rejouer.ps1
bash verification/rejouer.sh

### Résultats obtenus
| Vérification | Résultat |
| --- | --- |
| Compilation Maven | BUILD SUCCESS |
| Chargement des anciennes données | Réussi |
| Affichage des anciennes tâches | Réussi |
| Ajout d'une nouvelle tâche | Réussi |
| Modification d'une ancienne tâche | Réussi |
| Conservation des identifiants | Réussi |
| Conservation du format TF1 | Réussi |
| Sauvegarde des données | Réussi |
| Rechargement des données | Réussi |
| Intégrité du fichier de référence | Réussi |
| Script de compatibilité | COMPATIBILITE VALIDEE |
| Tests PowerShell | 10/10 |
| Tests Bash | 10/10 |

### Conclusion
Les vérifications réalisées démontrent que la migration vers Maven préserve la compatibilité avec les anciennes sauvegardes testées de TaskFlow.

Les anciennes données peuvent être chargées, modifiées, sauvegardées et rechargées sans perte d'information constatée.

Aucune régression n'a été détectée dans les scénarios exécutés.

# Vérification de la journalisation — MP2-06
Responsable · Membre 4

### Objectif
Vérifier le fonctionnement du système de journalisation et s'assurer que son intégration ne modifie pas le comportement existant de TaskFlow.
Tests fonctionnels de journalisation
| Identifiant | Scénario | Niveau attendu | Résultat |
| --- | --- | --- | --- |
| INFO-01 | Démarrage de TaskFlow | INFO | À confirmer |
| INFO-02 | Chargement des tâches | INFO | À confirmer |
| INFO-03 | Sauvegarde réussie | INFO | À confirmer |
| INFO-04 | Sauvegarde avant fermeture | INFO | À confirmer |
| INFO-05 | Arrêt de TaskFlow | INFO | À confirmer |
| WARN-01 | Choix de menu invalide | WARN | À confirmer |
| WARN-02 | Identifiant inconnu | WARN | À confirmer |
| WARN-03 | Tentative de terminer une tâche déjà terminée | WARN | À confirmer |
| WARN-04 | Saisie invalide | WARN | À confirmer |
| WARN-05 | Réponse de fermeture invalide | WARN | À confirmer |
| ERROR-01 | Fichier de sauvegarde invalide | ERROR | À confirmer |
| ERROR-02 | Échec de sauvegarde | ERROR | À confirmer |
| ERROR-03 | Échec de sauvegarde avant fermeture | ERROR | À confirmer |

### Tests de non-régression
Les scripts de vérification ont été adaptés pour prendre en compte les dépendances Maven introduites par la journalisation.
| Vérification | Résultat attendu | Résultat obtenu |
| --- | --- | --- |
| Compilation Maven | BUILD SUCCESS | À confirmer |
| Script PowerShell | 10/10 | À confirmer |
| Script Bash | 10/10 | À confirmer |
| Compatibilité des anciennes données TF1 | VALIDÉE | À confirmer |
| Conservation des affichages console | Conforme | À confirmer |
| Création du fichier taskflow.log | Conforme | À confirmer |
| Absence de titres des tâches dans les journaux | Conforme | À confirmer |

### Protection des données
Les tests de journalisation sont réalisés dans des environnements temporaires indépendants afin de protéger les données originales de l'application.

### Conclusion
La validation de MP2-06 nécessite la réussite des tests de journalisation, des scénarios de non-régression et du test de compatibilité des anciennes données.

# Vérification de la gestion des erreurs d'exportation Excel — TF-17
Responsable
Membre 2.

### Objectif
Vérifier le bon fonctionnement de l'exportation Excel, la gestion des erreurs, la journalisation, la protection des données et l'absence de régression des fonctionnalités existantes.

### Environnement de test
| Élément | Description |
| --- | --- |
| Système d'exploitation | Windows |
| Langage | Java 17 |
| Outil de compilation | Maven Wrapper |
| Terminal | PowerShell et Git Bash |
| Application | TaskFlow |
| Version | 1.1.0 |
| Branche | feature/m2-tf17-erreurs-export-excel |
| Bibliothèque d'exportation | Apache POI |
| Journalisation | SLF4J et Logback |

### Résultats des tests fonctionnels
| Test | Scénario | Résultat attendu | Résultat |
| --- | --- | --- | --- |
| T01 | Exportation normale | Création du fichier Excel contenant les tâches | Réussi, avec réserve sur l'encodage |
| T02 | Chemin invalide | Refus de l'exportation et message d'erreur | À confirmer |
| T03 | Fichier Excel verrouillé | Refus de l'exportation | Réussi |
| T04 | Permissions insuffisantes | Refus de l'écriture | À confirmer |
| T05 | Journalisation des erreurs | Présence des messages ERROR dans les journaux | À confirmer |
| T06 | Continuité de l'application | Retour au menu après une erreur | Réussi |
| T07 | Protection des données | Empreintes SHA256 inchangées après un échec | À confirmer |
| T08 | Exportation après déverrouillage | Création ou remplacement du fichier Excel | Réussi |

### Tests de non-régression
Les scripts PowerShell et Bash ont été exécutés afin de vérifier les fonctionnalités existantes de TaskFlow.
| Scénario | Fonctionnalité | PowerShell | Bash |
| --- | --- | --- | --- |
| S01 | Ajouter une tâche | À confirmer | À confirmer |
| S02 | Afficher les tâches | À confirmer | À confirmer |
| S03 | Terminer une tâche | À confirmer | À confirmer |
| S04 | Modifier la priorité | À confirmer | À confirmer |
| S05 | Gérer une échéance | À confirmer | À confirmer |
| S06 | Supprimer une échéance | À confirmer | À confirmer |
| S07 | Sauvegarder les tâches | À confirmer | À confirmer |
| S08 | Recharger les tâches | À confirmer | À confirmer |
| S09 | Gérer un fichier absent | À confirmer | À confirmer |
| S10 | Gérer une saisie invalide | À confirmer | À confirmer |

### Difficultés rencontrées
- Le verrouillage du fichier Excel empêchait le calcul de son empreinte SHA256 tant que le fichier était ouvert.
- Un avertissement Log4j2 a été observé pendant l'utilisation d'Apache POI.
- Une anomalie d'affichage des caractères accentués a été constatée pendant le test d'exportation normale.
- Des échecs ont été rencontrés lors des premiers tests de non-régression.

### Ajustements apportés
- Calcul de l'empreinte SHA256 avant le verrouillage du fichier Excel.
- Fermeture complète d'Excel avant de tester à nouveau l'exportation.
- Correction des problèmes rencontrés lors des tests de non-régression.
- Signalement de l'avertissement Log4j2 pour son traitement dans MP2-09.

### Conclusion
Les tests observés confirment le fonctionnement de l'exportation normale, la gestion d'un fichier Excel verrouillé et la reprise de l'exportation après son déverrouillage.

La validation complète de TF-17 nécessite la confirmation des derniers résultats de vérification.

# Mini-projet 3 — Tests automatisés et vérifications

## MP3-02 — Correction d'une régression et ajout de tests automatisés
- **Responsable** : Membre 2.

### Objectif
Identifier une anomalie dans le mécanisme de sauvegarde des tâches, la reproduire à l'aide de tests automatisés, apporter une correction et vérifier l'absence de régression.

### Anomalie identifiée
La classe SauvegardeTaches acceptait la sauvegarde de plusieurs tâches possédant le même identifiant. Cette situation pouvait également entraîner le remplacement d'un fichier de sauvegarde valide par un fichier contenant des données invalides.
Tests réalisés avant la correction
Deux tests automatisés ont été réalisés dans la classe SauvegardeTachesTest.java.
| Test | Comportement attendu | Résultat initial |
| --- | --- | --- |
| Sauvegarde avec des identifiants dupliqués | Refuser la sauvegarde | Échec |
| Protection du fichier de sauvegarde existant | Conserver le contenu initial du fichier | Échec |

L'exécution des tests avant la correction a produit le résultat BUILD FAILURE, confirmant ainsi l'anomalie.

### Correction apportée
La classe SauvegardeTaches.java a été modifiée afin de vérifier l'unicité des identifiants avant l'écriture des données dans le fichier de sauvegarde.

Lorsqu'un identifiant dupliqué est détecté, la sauvegarde est refusée et le fichier existant est préservé.

### Résultats après la correction
| Indicateur | Avant correction | Après correction |
| --- | --- | --- |
| Tests exécutés | 2 | 2 |
| Tests réussis | 0 | 2 |
| Tests échoués | 2 | 0 |
| Construction Maven | BUILD FAILURE | BUILD SUCCESS |

Couverture du code
Le rapport JaCoCo obtenu après la correction présente les résultats suivants pour la classe SauvegardeTaches lors de cette vérification :
| Indicateur | Couverture |
| --- | --- |
| Instructions | 85 % |
| Branches | 75 % |

Commande de vérification
.\mvnw.cmd clean verify

### Preuves de vérification
Les captures d'écran suivantes seront intégrées à la documentation :
- Résultats des tests avant la correction : BUILD FAILURE.
- Résultats des tests après la correction : BUILD SUCCESS.
- Rapport de couverture JaCoCo.

### Conclusion
La correction apportée permet de garantir l'unicité des identifiants lors de la sauvegarde et de préserver les données existantes en cas de tentative de sauvegarde invalide.

Les deux tests automatisés sont réussis après la correction et constituent un filet de sécurité contre la réapparition de cette anomalie.

## MP3-03 — Mise en place des tests unitaires avec JUnit et JaCoCo
- **Responsable** : Membre 2.

### Objectif
Mettre en place des tests unitaires automatisés afin de vérifier le comportement des classes de TaskFlow et de mesurer la couverture du code.

### Outils utilisés
| Outil | Rôle |
| --- | --- |
| JUnit 5 | Écriture et exécution des tests unitaires |
| JaCoCo 0.8.12 | Mesure de la couverture du code |
| Maven Surefire 3.5.2 | Exécution automatique des tests avec Maven |
| Maven Wrapper | Reproductibilité de la construction |

### Travail réalisé
- Configuration de JUnit et JaCoCo dans le fichier pom.xml.
- Mise en place du dossier src/test/java/taskflow/.
- Création des classes de tests unitaires.
- Vérification des comportements normaux et des cas d'erreur.
- Exécution automatique des tests avec Maven.
- Génération et analyse du rapport de couverture JaCoCo.

### Classes vérifiées
| Classe | Vérifications réalisées |
| --- | --- |
| Tache | Création, validation des attributs, priorité, statut et échéance |
| GestionTachesImpl | Ajout, recherche, modification et gestion des tâches |
| ValidateurTaches | Validation des données et traitement des valeurs invalides |

### Commandes utilisées
Exécution des tests unitaires :
.\mvnw.cmd test
Exécution des tests et génération du rapport JaCoCo :
.\mvnw.cmd clean verify
Ouverture du rapport de couverture :
Start-Process .\target\site\jacoco\index.html

### Résultats de la couverture JaCoCo
| Classe | Couverture des instructions | Couverture des branches |
| --- | --- | --- |
| Tache | 100 % | 100 % |
| GestionTachesImpl | 97 % | 93 % |
| ValidateurTaches | 100 % | 100 % |

Ces résultats correspondent aux vérifications réalisées dans le cadre de MP3-03, avant les améliorations supplémentaires de MP3-11.

### Preuves de vérification
- Capture d'écran de l'exécution des tests JUnit.
- Capture d'écran du rapport JaCoCo initial.
- Capture d'écran du rapport JaCoCo après l'ajout des tests.
- Pull Request nº 103.

### Conclusion
L'intégration de JUnit et JaCoCo permet d'automatiser les tests unitaires et d'identifier les parties du code insuffisamment couvertes.

Les résultats obtenus montrent une bonne couverture des classes du modèle et du service. Ces tests constituent un filet de sécurité pour les prochaines modifications de TaskFlow.

## MP3-04 — Tests automatisés de configuration
- **Responsable** : Membre 2.

### Objectif
Vérifier le fonctionnement du système de configuration de TaskFlow à l'aide de tests unitaires JUnit 5 et mesurer la couverture du code avec JaCoCo.

### Travail réalisé
Une classe ConfigurationTest.java a été créée afin de vérifier :
- Le chargement des environnements dev, test et prod.
- L'utilisation des valeurs par défaut.
- La gestion des environnements invalides.
- La personnalisation des chemins de sauvegarde et d'exportation.
- L'ordre de priorité des sources de configuration.
- La gestion des propriétés manquantes ou invalides.
- La validation de la clé des rapports.
- La gestion des paramètres nuls et des espaces.
Les tests utilisent des données fictives afin de ne pas dépendre de la configuration réelle de l'ordinateur.

### Règles de configuration vérifiées
- Environnement par défaut : dev lorsque APP_ENV est absent.
- Environnements autorisés : dev, test et prod ; un environnement invalide est refusé.
- Ordre de priorité décroissant : paramètres JVM (-D), variables d'environnement, fichier application-<env>.properties, fichier application.properties.
- La propriété rapports.cle (variable RAPPORTS_CLE) est obligatoire ; une valeur absente ou vide est refusée après résolution des sources.
- Les tests utilisent une clé fictive. Aucun secret réel ne doit être versionné.

### Commandes de vérification
.\mvnw.cmd "-Dtest=ConfigurationTest" test
.\mvnw.cmd clean verify
Start-Process .\target\site\jacoco\index.html

### Résultats de la couverture JaCoCo
| Indicateur | Résultat |
| --- | --- |
| Couverture des instructions | 88 % |
| Couverture des branches | 92 % |
| Lignes couvertes | 44/50 |
| Méthodes couvertes | 9/10 |
| Couverture du constructeur | 100 % |
| Couverture de la méthode resoudre() | 100 % |

Ces résultats sont ceux de MP3-04, avant les améliorations de MP3-11.

### Tests de non-régression
| Vérification | Résultat |
| --- | --- |
| Tests automatisés JUnit | Réussis |
| Construction Maven | BUILD SUCCESS |
| Scénarios PowerShell | 10/10 |
| Scénarios Bash | 10/10 |
| Compatibilité des anciennes sauvegardes | Validée |

### Conclusion
Les tests réalisés permettent de vérifier les principales règles de configuration de TaskFlow. Les résultats obtenus montrent une couverture satisfaisante du code et confirment la conservation des fonctionnalités existantes.

Les parties non couvertes concernent principalement le chargement depuis l'environnement réel et certaines situations d'erreur liées aux ressources.

## MP3-11 — Vérification de la couverture et non-régression

### Objectif
Améliorer la couverture des tests automatisés de TaskFlow et vérifier
que les modifications apportées durant le mini-projet 3 ne provoquent
pas de régression dans les fonctionnalités existantes.

### Travail réalisé
- Analyse du rapport de couverture JaCoCo.
- Identification des classes insuffisamment couvertes.
- Création de la classe MenuConsoleTest.java.
- Création de la classe MainTest.java.
- Simulation des interactions avec le menu console.
- Vérification du démarrage et de la fermeture de l'application.
- Vérification du chargement et de la sauvegarde des tâches.
- Utilisation de dossiers temporaires pour isoler les données de test.
- Exécution des tests automatisés avec JUnit 5 et Maven.
- Amélioration de la couverture des tests de configuration.
- Exécution des scénarios de non-régression.
- Adaptation du script de compatibilité à la configuration externalisée.
- Vérification de la compatibilité des anciennes sauvegardes au format TF1.
- Génération du rapport final JaCoCo.
- Vérification de la construction du JAR exécutable.

### Résultats de la couverture JaCoCo
| Package | Instructions avant | Instructions après | Branches avant | Branches après |
| --- | --- | --- | --- | --- |
| taskflow.stockage | 67 % | 67 % | 81 % | 81 % |
| taskflow.console | 0 % | 83 % | 0 % | 93 % |
| taskflow | 0 % | 50 % | N/A | N/A |
| taskflow.export | 91 % | 91 % | 90 % | 90 % |
| taskflow.configuration | 88 % | 92 % | 92 % | 92 % |
| taskflow.service | 97 % | 97 % | 94 % | 94 % |
| taskflow.modele | 100 % | 100 % | 100 % | 100 % |
| Total | 55 % | 82 % | 64 % | 91 % |

### Bilan de la couverture
| Indicateur | Avant | Après |
| --- | --- | --- |
| Instructions couvertes | 1 210/2 192 | 1 813/2 192 |
| Branches couvertes | 130/203 | 185/203 |
| Lignes couvertes | 328/656 | 531/656 |
| Méthodes couvertes | 42/76 | 64/76 |
| Classes couvertes | 10/15 | 12/15 |

La couverture globale des instructions est passée de 55 % à 82 %,
soit une progression de 27 points de pourcentage.

La couverture globale des branches est passée de 64 % à 91 %,
soit également une progression de 27 points de pourcentage.

Les améliorations concernent principalement le menu console,
la classe Main et la configuration de l'application.

### Résultats des tests automatisés JUnit
Les tests automatisés ont été exécutés à l'aide de la commande :

```powershell
.\mvnw.cmd clean verify
```
| Classe de test | Tests réussis | Échecs | Erreurs | Ignorés |
| --- | --- | --- | --- | --- |
| ConfigurationTest | 27 | 0 | 0 | 0 |
| MenuConsoleTest | 23 | 0 | 0 | 0 |
| ExcelExporterTest | 12 | 0 | 0 | 0 |
| MainTest | 6 | 0 | 0 | 0 |
| TacheTest | 28 | 0 | 0 | 0 |
| GestionTachesImplTest | 39 | 0 | 0 | 0 |
| ValidateurTachesTest | 22 | 0 | 0 | 0 |
| ChargementTachesTest | 12 | 0 | 0 | 0 |
| FormatTachesTest | 12 | 0 | 0 | 0 |
| SauvegardeTachesTest | 10 | 0 | 0 | 0 |
| Total | 191 | 0 | 0 | 0 |

Les 191 tests automatisés ont été exécutés avec succès,
sans échec, sans erreur et sans test ignoré.

La construction Maven s'est terminée avec le message
BUILD SUCCESS.

### Tests de non-régression
Les scénarios de vérification issus des mini-projets précédents
ont été réutilisés afin de vérifier la stabilité des fonctionnalités
existantes de TaskFlow.
| Vérification | Résultat | État |
| --- | --- | --- |
| Tests automatisés JUnit | 191/191 réussis | Validé |
| Construction Maven clean verify | BUILD SUCCESS | Validé |
| Scénarios PowerShell | 10/10 réussis | Validé |
| Scénarios Bash | 10/10 réussis | Validé |
| Compatibilité des anciennes sauvegardes | COMPATIBILITE VALIDEE | Validé |
| Génération du JAR exécutable | Réussie | Validé |
| Génération du rapport JaCoCo | Réussie | Validé |

#### Résultats des scénarios PowerShell
| Scénario | Résultat |
| --- | --- |
| S01 — Ajouter une tâche | Réussi |
| S02 — Afficher les tâches | Réussi |
| S03 — Terminer une tâche | Réussi |
| S04 — Modifier la priorité | Réussi |
| S05 — Gérer une échéance | Réussi |
| S06 — Supprimer une échéance | Réussi |
| S07 — Sauvegarder les tâches | Réussi |
| S08 — Recharger les tâches | Réussi |
| S09 — Fichier absent | Réussi |
| S10 — Saisie invalide | Réussi |
| Total | 10/10 |

Aucune régression n'a été détectée lors de l'exécution
des dix scénarios PowerShell.
#### Compatibilité des anciennes sauvegardes
Le script verification/verifier-compatibilite.ps1 a été exécuté
afin de vérifier la compatibilité des anciennes sauvegardes.

Les vérifications ont porté sur :
- L'intégrité du fichier de référence.
- La reconnaissance du format TF1.
- Le chargement des anciennes tâches.
- La conservation des données après consultation.
- L'ajout et la sauvegarde d'une nouvelle tâche.
- La conservation des anciennes tâches.
- Le rechargement des tâches après sauvegarde.
- L'intégrité du fichier de référence après les tests.
Après adaptation du script à la configuration externalisée,
le test de compatibilité a été validé.

### Difficultés rencontrées et solutions
| Difficulté rencontrée | Solution apportée |
| --- | --- |
| Affichage des anciens résultats dans le rapport JaCoCo. | Reconstruction complète du projet avec Maven et régénération du rapport. |
| Faible couverture de la classe MenuConsole. | Création de tests simulant les interactions avec le menu console. |
| Absence de couverture de la classe Main. | Création de tests de démarrage et de fermeture de l'application. |
| Risque d'interruption de Maven par System.exit(1). | Limitation des tests directs de Main aux situations normales d'exécution. |
| Échec du script de compatibilité après l'intégration de la configuration externalisée. | Définition d'un environnement de test et d'une clé fictive dans le script. |
| Risque de modification des variables d'environnement personnelles. | Conservation et restauration des variables initiales après les tests. |
| Suppression du rapport JaCoCo lors de l'exécution des scripts de vérification. | Régénération du rapport avec la commande Maven clean verify. |

### Preuves de vérification à intégrer
- Rapport JaCoCo avant et après MP3-11.
- Résultats Maven/JUnit, PowerShell et compatibilité TF1.
- Sortie Bash vérifiée avec 10 scénarios réussis.

### Conclusion
L'ajout des tests de MenuConsole et de Main, ainsi que
l'amélioration des tests de configuration, ont permis
d'augmenter la couverture du code de TaskFlow.

La couverture globale atteint désormais 82 % pour les
instructions et 91 % pour les branches.

Les 191 tests automatisés et les dix scénarios PowerShell
ont été exécutés avec succès. La compatibilité des anciennes
sauvegardes au format TF1 a également été validée.

Les anciennes classes de tests manuels ont été conservées
dans le calcul de la couverture afin de ne pas augmenter
artificiellement les résultats.

La construction Maven et la génération du JAR exécutable
ont été réalisées avec succès.

Les vérifications effectuées montrent une amélioration de
la qualité du code et une conservation des fonctionnalités
existantes dans les scénarios exécutés. Le responsable a confirmé la clôture de MP3-11 ; les dix scénarios Bash ont également été exécutés avec succès.

- **Responsable** : Membre 2.
- **Date de vérification** : 13 décembre 2026.

---

## TF-18 — Résumé des tâches (option 10)

### Objectif
Permettre à l'utilisateur de produire un résumé de ses tâches
et de l'envoyer au service de rapports, sans appel réseau réel.

### Travail réalisé
- Création de `ResumeTaches` : calcul des tâches à faire,
  terminées, en retard et du total, sans modifier les tâches.
- Création de `ServiceRapports` : envoi simulé vers l'adresse
  `RAPPORTS_URL` de l'environnement et masquage de la clé
  `RAPPORTS_CLE` (quatre premiers caractères suivis de `****`).
- Ajout de l'option « 10 - Envoyer un résumé des tâches » au menu.
- Transmission de la configuration (environnement, adresse, clé)
  au menu depuis `Main`.
- Mise à jour des dix sorties de référence (`verification/references`)
  pour la nouvelle ligne du menu.

### Règles vérifiées
- Une tâche est en retard si elle est à faire et que son échéance
  est antérieure à la date du jour.
- Une tâche dont l'échéance est aujourd'hui n'est pas en retard.
- Une tâche terminée ou sans échéance n'est jamais en retard.
- La clé n'apparaît jamais en clair, ni à l'écran ni dans les journaux.

### Scénarios de vérification

#### V-TF18-01 — Résumé normal
- Étapes : ajouter trois tâches, en terminer une, choisir l'option 10.
- Résultat attendu : 2 à faire, 1 terminée, 0 en retard, total 3;
  l'adresse du service de rapports est affichée.
- Résultat obtenu : conforme.
- Statut : Réussi (`MenuConsoleTest.envoyerResumeNormal`).

#### V-TF18-02 — Liste vide
- Étapes : démarrer sans tâche, choisir l'option 10.
- Résultat attendu : message « Aucune tâche enregistrée. » et
  tous les compteurs à 0, sans erreur.
- Résultat obtenu : conforme.
- Statut : Réussi (`MenuConsoleTest.envoyerResumeListeVide`,
  `ResumeTachesTest.calculerResumeListeVide`).

#### V-TF18-03 — Tâches en retard
- Étapes : charger une tâche à faire échue, une tâche terminée échue
  et une tâche future, choisir l'option 10.
- Résultat attendu : 1 tâche en retard.
- Résultat obtenu : conforme.
- Statut : Réussi (`MenuConsoleTest.envoyerResumeAvecTachesEnRetard`,
  `ResumeTachesTest.compterTachesEnRetard`).

#### V-TF18-04 — Masquage de la clé
- Étapes : configurer la clé fictive `cle-fictive-test`, choisir l'option 10.
- Résultat attendu : affichage de `Clé d'API : cle-****`; la clé
  complète n'apparaît nulle part.
- Résultat obtenu : conforme.
- Statut : Réussi (`MenuConsoleTest.masquerCleDansResume`,
  `ServiceRapportsTest.masquerCle`).

#### V-TF18-05 — Tâches non modifiées
- Étapes : ajouter une tâche, choisir l'option 10, consulter la tâche.
- Résultat attendu : titre, priorité, statut et échéance inchangés.
- Résultat obtenu : conforme.
- Statut : Réussi (`MenuConsoleTest.resumeNeModifiePasLesTaches`).

### Exécution manuelle sur le JAR

```powershell
./mvnw.cmd -B verify
$env:APP_ENV = "dev"
$env:RAPPORTS_CLE = "cle-fictive-dev"
java -jar target/taskflow-1.2.0-SNAPSHOT.jar
```

Sortie obtenue (trois tâches, dont une terminée et une échue) :

```text
========== RÉSUMÉ DES TÂCHES ==========
Tâches à faire   : 2
Tâches terminées : 1
Tâches en retard : 1
Nombre total     : 3
--------------------------------------
Environnement : dev
Envoi (simulé) vers : https://dev.rapports.example.invalid
Clé d'API : cle-****
{
    "aFaire": 2,
    "terminees": 1,
    "enRetard": 1,
    "total": 3
}
Résumé envoyé (simulation, aucun appel réseau).
```

### Résultats
- Tests JUnit : 216 tests exécutés, 0 échec (`./mvnw -B verify`).
- Non-régression : 10 scénarios sur 10 réussis (`verification/rejouer.ps1`).

- **Responsable** : Membre 5.
- **Date de vérification** : 18 décembre 2026.

---

## MP3-13 — Livraison et retour arrière

### Objectif
Vérifier qu'il est possible de revenir à une version précédente de
TaskFlow publiée dans GHCR, sans perdre de données et sans recompiler.

### Environnement
- Windows 11, PowerShell 5.1.
- Docker Desktop 4.103.0 (moteur Docker 29.10.2, WSL 2).
- Paquet public `ghcr.io/heisdearest/taskflow` (téléchargement sans connexion).
- Volume de données dédié à l'essai : `taskflow-data-m5-retour`.
- Clé `RAPPORTS_CLE` fictive.

| Étiquette | Rôle | Commit de `main` | Empreinte de l'image |
| --- | --- | --- | --- |
| `1.2.0-SNAPSHOT` | Version précédente | `6027131` (PR #115) | `sha256:7c4eaae120a9…` |
| `1.2.0` (= `latest`) | Version récente | `3877e9f` (PR #119) | `sha256:088fcf292e70…` |

### Procédure
Script : `verification/retour-arriere.ps1`. Il n'utilise que les images
publiées : aucun `mvnw`, aucun `docker build`. Les trois exécutions
partagent le même volume.

| Étape | Image | Actions dans le menu | Résultat attendu |
| --- | --- | --- | --- |
| 4 | `1.2.0-SNAPSHOT` | Ajouter 2 tâches (1), afficher (2), sauvegarder (7), quitter (0, O) | « Sauvegarde réussie. » |
| 5 | `1.2.0` | Afficher (2), terminer la tâche 1 (3), ajouter une tâche (1), résumé (10), sauvegarder (7), quitter (0, O) | Les 2 tâches de la version précédente sont retrouvées |
| 6 | `1.2.0-SNAPSHOT` | Afficher (2), résumé (10), quitter (0, N) | Les 3 tâches sont retrouvées, dont 1 terminée |

### Résultats
Exécution du 19 décembre 2026 : **13 vérifications réussies sur 13**.

- Moteur Docker disponible ; paquet GHCR public.
- Les deux images sont téléchargées depuis GHCR. Leurs étiquettes OCI
  indiquent les versions `1.2.0-SNAPSHOT` (commit `6027131`) et `1.2.0`
  (commit `3877e9f`).
- Étape 4 : deux tâches créées et sauvegardées par `1.2.0-SNAPSHOT`.
- Étape 5 : `1.2.0` relit les deux tâches, termine la tâche 1, ajoute
  la tâche 3 et sauvegarde.
- Étape 6 : après le retour à `1.2.0-SNAPSHOT`, les trois tâches sont
  présentes, avec la tâche 1 au statut `TERMINEE`. Le résumé indique
  2 tâches à faire, 1 terminée, 0 en retard, 3 au total.
- La clé est affichée masquée (`cle-****`).

Sortie de l'étape 6 (extrait) :

```text
Identifiant : 1
Titre       : Preparer la remise MP3
Statut      : TERMINEE
Identifiant : 2
Titre       : Verifier le retour arriere
Statut      : A_FAIRE
Identifiant : 3
Titre       : Tache creee en 1.2.0
Statut      : A_FAIRE
Nombre total de tâches : 3
```

### Remarque
Les deux images contiennent le même code applicatif : entre
`1.2.0-SNAPSHOT` et `1.2.0`, seuls le numéro de version et la
documentation ont changé (MP3-15). La vérification démontre donc le
mécanisme de retour arrière (changer d'étiquette d'image en gardant le
volume), et non l'annulation d'une fonctionnalité. Le format de
sauvegarde TF1 est identique dans les deux versions.

### Reproduire la vérification
```powershell
.\verification\retour-arriere.ps1              # avec une pause par étape (captures)
.\verification\retour-arriere.ps1 -SansPause   # exécution continue
docker volume rm taskflow-data-m5-retour        # nettoyage du volume d'essai
```

- **Responsable** : Membre 1.
- **Date de vérification** : 19 décembre 2026.
