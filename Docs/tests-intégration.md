# INF1763 — TaskFlow
## Rapport des tests d'intégration

1. Introduction

Ce document présente les tests fonctionnels et les tests d'intégration de l'application TaskFlow, développée en Java par une équipe de cinq membres.

Les tests visent à vérifier le fonctionnement des récits utilisateurs TF-01 à TF-16 après l'intégration des contributions dans la branche develop.

2. Environnement de test
. Application : TaskFlow
. Langage : Java
. Interface : Console
. Environnement de développement : Visual Studio Code
. Gestion de versions : Git et GitHub
. Branche testée : develop
. Date des tests :2026-12-04
. Version de Java : "17.0.17" 2025-10-21
. Révision Git testée : b610dce

Les tests sont réalisés dans des dossiers isolés afin de préserver les données principales de l'application.

3. Objectifs des tests

Les tests ont pour objectifs de vérifier :

. La création et l'affichage des tâches.
. La modification des statuts et des priorités.
. La gestion des dates d'échéance.
. La sauvegarde et le chargement des données.
. La gestion des fichiers absents ou invalides.
. La gestion des erreurs de sauvegarde.
. L'unicité des identifiants.
. La fermeture correcte de l'application.
. L'exportation des tâches vers un fichier Excel (.xlsx).

4. Résultats des tests

| ID  | Récit | Résultat | Observation |
|-----|-------|----------|-------------|
| T01 | TF-01 | Réussi   | Création d'une tâche avec identifiant unique ; titre vide refusé. |
| T02 | TF-02 | Réussi   | Affichage correct des informations de la tâche. |
| T03 | TF-03 | Réussi   | Un message explicite apparaît lorsque la liste est vide. |
| T04 | TF-04 | Réussi   | Le statut devient TERMINEE ; une seconde clôture est correctement gérée. |
| T05 | TF-05 | Réussi   | La priorité est modifiée ; une valeur invalide est refusée. |
| T06 | TF-06 | Réussi   | L'échéance est ajoutée et une seconde attribution est refusée. |
| T07 | TF-07 | Réussi   | L'ancienne échéance est remplacée par la nouvelle. |
| T08 | TF-08 | Réussi   | L'échéance est supprimée sans supprimer la tâche. |
| T09 | TF-09 | Réussi   | Le fichier de sauvegarde est créé avec les tâches enregistrées. |
| T10 | TF-10 | Réussi   | Les tâches sauvegardées sont automatiquement rechargées au démarrage. |
| T11 | TF-11 | Réussi   | L'application démarre correctement sans fichier de sauvegarde. |
| T12 | TF-12 | Réussi   | Le fichier corrompu est détecté et n'est pas écrasé. |
| T13 | TF-13 | Réussi   | Une erreur de sauvegarde est détectée et signalée. |
| T14 | TF-14 | Réussi   | Le nouvel identifiant est supérieur au maximum des identifiants chargés. |
| T15 | TF-15 | Réussi   | La fermeture avec sauvegarde, sans sauvegarde et avec réponse invalide fonctionne correctement. |
| T16 | TF-16 | Réussi   | Export de toutes les tâches vers un fichier .xlsx à cinq colonnes ; échéance absente produisant une cellule vide ; erreur signalée si le fichier est ouvert. |

5. Anomalies détectées

Aucune anomalie détectée.

6. Synthèse des résultats
. Nombre total de tests : 16
. Tests réussis : 16
. Tests échoués : 0
. Tests non exécutés : 0

7. Conclusion

Les tests fonctionnels et d'intégration réalisés sur l'application TaskFlow ont permis de vérifier le bon fonctionnement des fonctionnalités développées par les cinq membres de l'équipe.

Au total, **16 sur 16 tests correspondant aux récits utilisateurs TF-01 à TF-16 ont été exécutés avec succès**, soit un taux de réussite de **100 %**.

Les tests ont notamment permis de valider la création et l'affichage des tâches, la modification des priorités et des statuts, la gestion des échéances, la sauvegarde et le chargement des données, la gestion des erreurs, la fermeture de l'application et l'exportation des tâches vers Excel.

**En conclusion, TaskFlow est considéré comme fonctionnel et prêt pour la livraison finale**, sous réserve de la vérification des derniers éléments documentaires et des exigences de remise du projet.

---

# Mini-projet 3 — Tests et vérifications complémentaires

## 1. Introduction

Le mini-projet 3 complète les tests fonctionnels et
d'intégration réalisés lors des précédents mini-projets
par des tests automatisés et des mesures de couverture.

Les vérifications permettent de détecter les régressions,
d'améliorer la qualité du code et de vérifier la conservation
des fonctionnalités existantes.

## 2. Environnement de test

| Élément | Description |
|---|---|
| Application | TaskFlow |
| Langage | Java 17 |
| Interface | Console |
| Construction | Maven Wrapper 3.9.16 |
| Tests automatisés | JUnit 5.11.4 |
| Exécution des tests | Maven Surefire 3.5.2 |
| Couverture | JaCoCo 0.8.12 |
| Gestion des versions | Git et GitHub |
| Environnement de test | test |
| Date de la campagne MP3-11 | 13 décembre 2026 |

Les tests utilisant des fichiers de données sont réalisés
dans des répertoires isolés afin de préserver les sauvegardes
principales de l'application.

## 3. Correction de régression — MP3-02

Une anomalie concernant la sauvegarde de tâches possédant
des identifiants dupliqués a été identifiée.

Deux tests automatisés ont permis de reproduire cette anomalie
avant sa correction.

| Vérification | Avant correction | Après correction |
|---|---|---|
| Refus des identifiants dupliqués | Échoué | Réussi |
| Protection de la sauvegarde existante | Échoué | Réussi |
| Construction Maven | BUILD FAILURE | BUILD SUCCESS |

La correction permet de refuser les identifiants dupliqués
et de préserver les données précédemment sauvegardées.

## 4. Tests unitaires — MP3-03

Les tests JUnit vérifient notamment :

- La création des tâches.
- La validation des titres.
- La gestion des identifiants.
- La modification des priorités.
- La modification des statuts.
- La gestion des échéances.
- Les comportements en présence de données invalides.

Les tests couvrent les comportements normaux, les cas
particuliers et les situations d'erreur.

## 5. Tests de configuration — MP3-04

Les tests de configuration portent notamment sur :

- La sélection de l'environnement.
- L'utilisation de l'environnement dev par défaut.
- La prise en charge des environnements dev, test et prod.
- Le refus des environnements invalides.
- L'ordre de priorité des paramètres.
- La présence de la clé obligatoire.
- Le refus des valeurs obligatoires absentes ou vides.

Commande d'exécution :

```powershell
.\mvnw.cmd "-Dtest=ConfigurationTest" test
```

## 6. Résultats des tests automatisés — MP3-11

Commande utilisée :

```powershell
.\mvnw.cmd clean verify
```

### Résultats JUnit

| Indicateur | Résultat |
|---|---:|
| Nombre total de tests | 191 |
| Tests réussis | 191 |
| Tests échoués | 0 |
| Erreurs | 0 |
| Tests ignorés | 0 |
| Taux de réussite | 100 % |

La construction Maven s'est terminée avec le message
BUILD SUCCESS.

## 7. Couverture du code

La couverture est mesurée à l'aide de JaCoCo.

| Indicateur | Avant MP3-11 | Après MP3-11 | Progression |
|---|---:|---:|---:|
| Instructions | 55 % | 82 % | +27 points |
| Branches | 64 % | 91 % | +27 points |

L'amélioration concerne principalement les classes du
menu console, la classe Main et la configuration.

Le rapport JaCoCo peut être généré avec la commande :

```powershell
.\mvnw.cmd clean verify
```

Il est disponible dans :

target/site/jacoco/index.html

## 8. Tests de non-régression

Les scénarios existants sont conservés afin de vérifier
la stabilité du comportement observable de TaskFlow.

| ID | Fonctionnalité | Résultat PowerShell |
|---|---|---|
| S01 | Ajouter une tâche | Réussi |
| S02 | Afficher les tâches | Réussi |
| S03 | Terminer une tâche | Réussi |
| S04 | Modifier la priorité | Réussi |
| S05 | Gérer une échéance | Réussi |
| S06 | Supprimer une échéance | Réussi |
| S07 | Sauvegarder les tâches | Réussi |
| S08 | Recharger les tâches | Réussi |
| S09 | Gérer un fichier absent | Réussi |
| S10 | Gérer une saisie invalide | Réussi |

### Exécution PowerShell

```powershell
.\verification\rejouer.ps1
```

Résultat enregistré : 10 scénarios réussis sur 10.

### Exécution Bash

```bash
bash verification/rejouer.sh
```

La clôture de MP3-11 a été confirmée par le responsable.
Lors de la validation finale du 19 décembre 2026 (section 12),
l'exécution Bash a réussi les 10 scénarios sur 10.

## 9. Compatibilité des anciennes sauvegardes

Le format de sauvegarde TF1 est conservé.

Les vérifications portent sur :

- Le chargement des anciennes sauvegardes.
- La conservation des tâches existantes.
- La conservation des identifiants.
- L'ajout de nouvelles tâches.
- La sauvegarde et le rechargement des données.
- La protection des fichiers de référence.

Commande utilisée :

```powershell
.\verification\verifier-compatibilite.ps1
```

Résultat : compatibilité validée par le responsable.

Le script a été rejoué le 19 décembre 2026 sur la version
1.2.0 : 18 contrôles réussis, compatibilité validée.

## 10. Difficultés rencontrées et solutions

| Difficulté | Solution |
|---|---|
| Identifiants dupliqués acceptés lors de la sauvegarde | Ajout d'une validation et de tests de régression |
| Couverture insuffisante du menu console | Ajout de tests automatisés |
| Couverture insuffisante de Main | Ajout de tests ciblés |
| Configuration obligatoire lors de l'exécution des scripts | Adaptation de l'environnement de test |
| Risque de modification des données principales | Utilisation de répertoires isolés |

## 11. Synthèse des vérifications

| Vérification | Résultat | État |
|---|---|---|
| Tests fonctionnels historiques MP2 | 16/16 | Validé |
| Correction MP3-02 | 2/2 après correction | Validé |
| Tests JUnit MP3-11 | 191/191 | Validé |
| Couverture des instructions | 82 % | Mesurée |
| Couverture des branches | 91 % | Mesurée |
| Non-régression PowerShell | 10/10 (MP3-11 et 19/12/2026) | Validé |
| Non-régression Bash | 10/10 (19/12/2026) | Validé |
| Compatibilité TF1 | Validée par le responsable ; 18/18 le 19/12/2026 | Validé |
| Construction Maven | BUILD SUCCESS | Validé |
| Tests JUnit version 1.2.0 | 216/216 | Validé |
| Couverture version 1.2.0 | 84 % des instructions, 91 % des branches | Mesurée |
| Construction Docker | Images 1.2.0-SNAPSHOT et 1.2.0 publiées dans GHCR ; retour arrière 13/13 | Validé |
| Intégration continue | Jobs build et publier réussis sur main (exécution 50454700670) | Validé |

Les résultats des différentes campagnes ne sont pas
additionnés, car certains tests peuvent couvrir les mêmes
fonctionnalités.

## 12. Validation finale

La validation finale a été réalisée le 19 décembre 2026,
après l'intégration de toutes les contributions dans develop.
Le code applicatif de la révision testée est identique à
celui du tag v1.2.0 (3877e9f) : seuls des scripts de
vérification et de la documentation ont été ajoutés depuis.

| Étape | Résultat |
|---|---|
| 1. Identifier la révision Git testée | a9219c5 sur develop (version 1.2.0) ; OpenJDK 17.0.17, Maven 3.9.16 |
| 2. Exécuter Maven clean verify | BUILD SUCCESS |
| 3. Vérifier les résultats JUnit | 216 tests réussis sur 216 ; 0 échec, 0 erreur, 0 ignoré |
| 4. Consulter le rapport JaCoCo | 84 % des instructions, 91 % des branches (17 classes) |
| 5. Exécuter les scénarios PowerShell et Bash | 10/10 sous PowerShell, 10/10 sous Git Bash |
| 6. Vérifier la compatibilité des anciennes sauvegardes | 18 contrôles réussis, compatibilité validée |
| 7. Vérifier le fonctionnement du conteneur Docker | Images 1.2.0-SNAPSHOT et 1.2.0 téléchargées depuis GHCR et exécutées ; retour arrière vérifié, 13 contrôles sur 13 (verification.md, MP3-13) |
| 8. Vérifier le fonctionnement de l'intégration continue | Exécution 50454700670 sur main : jobs build et publier réussis |
| 9. Actualiser les résultats dans la documentation | README.md, Docs/build.md et le présent document |

Les scripts de vérification ont été exécutés dans des
répertoires isolés : aucune donnée principale de
l'application n'a été modifiée.

## 13. Conclusion

Les vérifications réalisées lors du mini-projet 3 ont permis
de corriger une régression et d'améliorer la couverture
du code de TaskFlow.

La campagne MP3-11 présente 191 tests automatisés réussis,
une couverture de 82 % des instructions et de 91 % des branches.

Les dix scénarios PowerShell ont également été exécutés
avec succès.

Ces résultats contribuent à démontrer la stabilité des
fonctionnalités vérifiées.

La validation finale du 19 décembre 2026 (section 12)
confirme ces résultats sur la version 1.2.0, qui intègre
l'ensemble des contributions de l'équipe : 216 tests
réussis, couverture de 84 % des instructions et de 91 %
des branches, et dix scénarios réussis sous PowerShell
comme sous Bash.

Les résultats détaillés sont disponibles dans
[verification.md](./verification.md).