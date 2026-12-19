# Livraison continue — Projet TaskFlow

## INF1763 — Mini-projet 3 (MP3-09)

### 1. Objectif du document

Ce document décrit la publication automatique de l'image Docker
de TaskFlow dans GitHub Container Registry (GHCR) :

- quand l'image est publiée ;
- comment elle est construite à partir du JAR validé ;
- quelles étiquettes elle reçoit ;
- comment la récupérer, l'exécuter et revenir à une version précédente.

---

## 2. Vue d'ensemble

Le pipeline `.github/workflows/ci.yml` contient deux jobs :

| Job | Rôle | Déclenchement |
|---|---|---|
| `build` | Compilation, tests JUnit, JaCoCo, scénario S01, JAR | Push et PR sur `main` et `develop` |
| `publier` | Construction et publication de l'image Docker dans GHCR | Push sur `main` uniquement, après la réussite de `build` |

```text
push sur main
     │
     ▼
┌──────────┐  JAR testé (artefact taskflow-jar)  ┌───────────┐
│  build   │ ──────────────────────────────────▶ │  publier  │ ──▶ ghcr.io/heisdearest/taskflow
└──────────┘                                     └───────────┘
 tests + S01                                  docker build + push
```

---

## 3. Fonctionnement du job `publier`

### 3.1 Dépendance et condition

```yaml
publier:
  needs: build
  if: github.event_name == 'push' && github.ref == 'refs/heads/main'
```

- `needs: build` : la publication n'a lieu que si les tests, le scénario
  de non-régression et la construction du JAR ont réussi. Un échec de
  `build` empêche toute publication.
- La condition `if` limite la publication aux push sur `main`. Les Pull
  Requests et la branche `develop` exécutent le job `build` seulement :
  le job `publier` y apparaît comme ignoré (*skipped*).

### 3.2 Permissions

```yaml
permissions:
  contents: read
  packages: write
```

Le droit d'écriture dans GitHub Packages n'est accordé qu'au job
`publier`. Le job `build` garde les droits minimaux du workflow
(`contents: read`).

### 3.3 Réutilisation du JAR validé

Le job `build` publie le JAR comme artefact `taskflow-jar`. Le job
`publier` le télécharge avec `actions/download-artifact` dans `target/` :
l'image contient exactement le JAR qui a passé les tests. Maven n'est
pas exécuté une seconde fois.

Le chemin du JAR est transmis au Dockerfile par l'argument de
construction `JAR_FILE` :

```yaml
build-args: |
  JAR_FILE=target/taskflow-<version>.jar
```

Le `.dockerignore` n'autorise que le `Dockerfile` et
`target/taskflow-*.jar` dans le contexte de construction.

### 3.4 Authentification GHCR

```yaml
- uses: docker/login-action@v4
  with:
    registry: ghcr.io
    username: ${{ github.actor }}
    password: ${{ secrets.GITHUB_TOKEN }}
```

Le pipeline utilise le jeton temporaire `GITHUB_TOKEN`, créé par GitHub
pour chaque exécution et révoqué à la fin du job. Aucun jeton personnel
n'est enregistré dans le dépôt ni dans les secrets.

### 3.5 Nom et étiquettes de l'image

Nom de l'image :

```text
ghcr.io/heisdearest/taskflow
```

Le nom est construit à partir du propriétaire du dépôt
(`github.repository_owner`) et mis en minuscules par
`docker/metadata-action`, car GHCR refuse les majuscules.

Chaque publication reçoit trois étiquettes :

| Étiquette | Exemple | Rôle |
|---|---|---|
| `sha-<commit>` | `sha-e0f43f7` | Traçabilité : désigne le commit exact de `main` qui a produit l'image. Ne change jamais. |
| Version Maven | `1.2.0` | Version de TaskFlow, lue dans le nom du JAR. |
| `latest` | `latest` | Dernière image publiée depuis `main`. |

L'image porte aussi les étiquettes OCI standard
(`org.opencontainers.image.source`, `revision`, `created`, etc.).
`org.opencontainers.image.source` relie automatiquement le paquet
au dépôt GitHub.

### 3.6 Construction et publication

`docker/build-push-action` construit l'image à partir du `Dockerfile`
et du JAR téléchargé (`context: .`), puis la pousse dans GHCR avec
toutes ses étiquettes (`push: true`).

Le dernier step écrit un récapitulatif (commit et étiquettes publiées)
dans l'onglet *Summary* de l'exécution GitHub Actions.

---

## 4. Visibilité publique du paquet

À la première publication, GitHub crée le paquet `taskflow` dans le
compte du propriétaire du dépôt, en visibilité **privée**. Le
propriétaire (compte `Heisdearest`) le rend public une seule fois :

1. Ouvrir *Profil > Packages > taskflow*
   (`https://github.com/users/Heisdearest/packages/container/package/taskflow`).
2. Cliquer sur *Package settings*.
3. Dans *Danger Zone*, cliquer sur *Change visibility*, choisir
   **Public** et confirmer en saisissant le nom du paquet.

Une fois public, le paquet peut être téléchargé sans authentification.
Le réglage est conservé pour les publications suivantes.

---

## 5. Vérification de la publication

Après la fusion d'une Pull Request dans `main` :

1. Onglet *Actions* : l'exécution du workflow `CI` pour le push sur
   `main` affiche les jobs `build` puis `publier` en vert.
2. Le *Summary* de l'exécution liste les étiquettes publiées.
3. La page du paquet (*Packages > taskflow*) affiche la nouvelle version
   avec ses étiquettes `sha-…`, la version Maven et `latest`.
4. Sur un poste disposant de Docker :

```bash
docker pull ghcr.io/heisdearest/taskflow:latest
docker image inspect ghcr.io/heisdearest/taskflow:latest \
  --format '{{ index .Config.Labels "org.opencontainers.image.revision" }}'
```

La révision affichée doit correspondre au commit de `main`.

---

## 6. Exécution de l'image publiée

TaskFlow est une application interactive : le conteneur est lancé avec
`-it`. La clé du service de rapports est fournie à l'exécution, jamais
dans l'image.

```bash
docker run -it --rm \
  -e APP_ENV=prod \
  -e RAPPORTS_CLE="$RAPPORTS_CLE" \
  -v taskflow-data:/app/data \
  ghcr.io/heisdearest/taskflow:latest
```

Le volume `taskflow-data` conserve le fichier `data/taches.tf1`
entre deux exécutions.

---

## 7. Retour arrière

Les étiquettes `sha-<commit>` et de version ne sont jamais réécrites.
Pour revenir à une version précédente, il suffit d'exécuter l'image
correspondante au lieu de `latest` :

```bash
docker run -it --rm \
  -e APP_ENV=prod \
  -e RAPPORTS_CLE="$RAPPORTS_CLE" \
  -v taskflow-data:/app/data \
  ghcr.io/heisdearest/taskflow:sha-<commit-precedent>
```

Le volume de données est conservé : seule l'application change.
La liste des images disponibles est visible sur la page du paquet.

Exemple : revenir de `1.2.0` à la version précédente `1.2.0-SNAPSHOT`
en gardant les mêmes données :

```bash
docker run -it --rm \
  -e APP_ENV=prod \
  -e RAPPORTS_CLE="$RAPPORTS_CLE" \
  -v taskflow-data:/app/data \
  ghcr.io/heisdearest/taskflow:1.2.0-SNAPSHOT
```

Ce retour arrière a été vérifié (MP3-13) avec le script
`verification/retour-arriere.ps1` : les deux images sont téléchargées
depuis GHCR, des tâches créées avec `1.2.0-SNAPSHOT` sont relues et
modifiées par `1.2.0`, puis toutes retrouvées après le retour à
`1.2.0-SNAPSHOT`, sans recompilation. Les résultats sont consignés
dans [verification.md](./verification.md).

Pour corriger durablement `latest`, on annule le commit fautif sur
`main` (`git revert`) par une Pull Request : le pipeline republie
alors une image corrigée.

---

## 8. Sécurité

- Aucun secret n'est copié dans l'image : `.dockerignore` n'autorise que
  le `Dockerfile` et le JAR.
- `RAPPORTS_CLE` est fourni au conteneur à l'exécution (`-e` ou `.env`).
- La publication utilise `GITHUB_TOKEN` (temporaire), limité à
  `packages: write` dans le seul job `publier`.
- Les PR, y compris celles issues d'un fork, ne publient jamais d'image.
