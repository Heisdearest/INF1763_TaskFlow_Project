# Sécurité du dépôt — Projet TaskFlow

## INF1763 — Mini-projet 3 (MP3-10)

### 1. Objectif du document

Ce document décrit les règles adoptées par l'équipe pour :

- gérer les secrets de TaskFlow sans les exposer dans le dépôt ;
- empêcher l'intégration dans `main` de modifications non validées.

---

## 2. Gestion des secrets

### 2.1 Secret utilisé par TaskFlow

TaskFlow lit la clé du service de rapports dans la variable
d'environnement `RAPPORTS_CLE` (ou la propriété JVM `rapports.cle`).
Sans cette valeur, l'application refuse de démarrer.

La clé n'est jamais écrite dans le code, dans les fichiers
`application*.properties`, ni dans les journaux.

### 2.2 Configuration locale : `.env` et `.env.example`

| Fichier | Contenu | Versionné |
|---|---|---|
| `.env.example` | Modèle avec des valeurs fictives | Oui |
| `.env` | Valeurs réelles de chaque membre | Non |

Pour travailler en local :

```powershell
Copy-Item .env.example .env
```

puis remplacer `remplacer-par-votre-cle` par la clé réelle dans `.env`.
Docker Compose lit ce fichier grâce à `env_file` dans `compose.yaml`.

### 2.3 Exclusions

- `.gitignore` exclut `.env`, `.env.*` (sauf `.env.example`) ainsi que
  les clés et certificats (`*.pem`, `*.key`, `*.p12`, `*.jks`).
- `.dockerignore` exclut tous les fichiers sauf le `Dockerfile` et le JAR :
  aucun fichier `.env` ne peut être copié dans l'image Docker.

### 2.4 Secret GitHub Actions

La clé utilisée par le pipeline est enregistrée comme secret du dépôt :

- Nom : `RAPPORTS_CLE`
- Emplacement : *Settings > Secrets and variables > Actions*
- Valeur : générée aléatoirement, connue de GitHub uniquement

Dans `.github/workflows/ci.yml`, le secret est transmis à l'étape du
scénario de non-régression par une variable d'environnement :

```yaml
env:
  RAPPORTS_CLE: ${{ secrets.RAPPORTS_CLE }}
```

Règles d'utilisation sécurisée :

- Le secret n'est jamais affiché (`echo`) ni passé sur la ligne de commande.
- GitHub masque automatiquement sa valeur (`***`) dans les journaux.
- Le jeton du pipeline est limité à `contents: read`.
- Le pipeline n'utilise pas `pull_request_target` : le code d'une PR
  externe ne peut pas accéder aux secrets.
- Pour une PR issue d'un fork, GitHub ne transmet pas les secrets :
  le pipeline utilise alors une valeur fictive (`cle-fictive-ci`).
  Pour une PR interne, l'absence du secret fait échouer le pipeline.
- La publication de l'image dans GHCR (job `publier`, MP3-09) utilise le
  jeton temporaire `GITHUB_TOKEN`. Le droit `packages: write` n'est
  accordé qu'à ce job, qui ne s'exécute que pour un push sur `main`.
  Aucun jeton personnel n'est enregistré (voir [livraison.md](livraison.md)).

### 2.5 Vérification de l'absence de secrets versionnés

Vérification effectuée sur l'ensemble de l'historique Git :

- aucun fichier `.env`, clé ou certificat n'a été versionné ;
- les seules valeurs de `RAPPORTS_CLE` présentes sont fictives
  (`cle-fictive-dev`, `cle-fictive-ci`, `cle-fictive-test`) ;
- aucun jeton (GitHub, AWS) ni clé privée n'a été détecté.

Commandes utilisées :

```bash
git log --all --name-only --format= | grep -i -E "(^|/)\.env|\.pem$|\.key$"
git log --all -p -S "RAPPORTS_CLE"
```

### 2.6 En cas de fuite d'un secret

1. Révoquer ou régénérer immédiatement la clé concernée.
2. Mettre à jour le secret GitHub `RAPPORTS_CLE` et les fichiers `.env`.
3. Informer l'équipe.

Supprimer le commit ne suffit pas : la valeur reste dans l'historique
et dans les copies du dépôt.

---

## 3. Protection de la branche `main`

### 3.1 Règles configurées

| Règle | Valeur |
|---|---|
| Pull Request obligatoire | Oui |
| Approbations requises | 1 (un autre membre) |
| Approbations annulées après un nouveau commit | Oui |
| Vérification obligatoire | Job `build` du pipeline CI |
| Application aux administrateurs | Oui (aucun contournement) |
| Push forcé | Interdit |
| Suppression de la branche | Interdite |

### 3.2 Conséquences

- Aucun membre, administrateur compris, ne peut pousser directement sur `main`.
- Une PR vers `main` ne peut être fusionnée que si le job `build` est vert
  et qu'un autre membre l'a approuvée.
- Un test JUnit en échec ou une différence dans le scénario de
  non-régression rend le job `build` rouge et bloque la fusion.

### 3.3 Vérification de la protection

```bash
gh api repos/Heisdearest/INF1763_TaskFlow_Project/branches/main/protection
```

La configuration est aussi visible dans
*Settings > Branches > Branch protection rules > main*.
