# Documentation technique : architecture

Référence technique de Crevure Shop pour l'équipe : ce qui est en place, comment les briques se parlent, et comment les configurer. Chacun y pioche ce dont il a besoin.

Responsable : GONFIANTINI (architecture). Une info manque ou est fausse : signale-le, ou corrige-la dans une PR.

Légende : ✅ en place · 🔧 décidé, pas encore en place · ❓ à définir

## Sommaire

1. [Vue d'ensemble](#vue-densemble)
2. [Technologies et versions](#technologies-et-versions)
3. [VM de déploiement](#vm-de-déploiement)
4. [Docker Compose](#docker-compose)
5. [Base de données](#base-de-données)
6. [Backend](#backend)
7. [IA : Spring AI et Ollama](#ia--spring-ai-et-ollama)
8. [Frontend](#frontend)
9. [Tests et CI](#tests-et-ci)
10. [Points ouverts](#points-ouverts)

## Vue d'ensemble

```mermaid
flowchart TB
  client["Navigateur du client"]
  subgraph vm["VM Debian 13 · Docker Compose"]
    front["Frontend React<br/>frontend/"]
    back["Backend Spring Boot<br/>backend/"]
    db[("PostgreSQL<br/>composants")]
    ia["Ollama · ollama-config<br/>ministral-3:3b"]
  end
  client -- HTTP --> front
  front -- "REST / JSON" --> back
  back -- "SQL (JPA)" --> db
  back -- "Spring AI · HTTP :11434" --> ia
```

Le backend est une seule application : catalogue, règles de compatibilité et conseil IA.

**Parcours d'une demande à l'IA**

1. Le client saisit un budget, ou une configuration commencée et le budget restant.
2. Le backend cherche en base les pièces compatibles qui rentrent dans le budget (Java classique).
3. Il envoie au modèle la demande et cette courte liste de pièces réelles.
4. Le modèle choisit parmi ces pièces et explique son choix.
5. Le backend vérifie le résultat (pièces existantes, prix total, compatibilité) avant de répondre.

**Principe : le modèle choisit et explique, il n'invente ni pièce ni prix. La base fait foi.**

## Technologies et versions

| Partie | Choix | État |
|---|---|---|
| Langage backend | Java 25 | ✅ CI en Java 25 |
| Framework | Spring Boot 4.2.0 (Web, Data JPA, Validation), Lombok | ✅ `backend/` |
| IA | Spring AI + Ollama | 🔧 |
| Modèle | `ministral-3:3b` | ✅ testé sur la VM |
| Base de données | PostgreSQL | ✅ (800 composants) |
| Frontend | React 19 avec Vite (version donnée par le squelette, à valider) | ✅ `frontend/` |
| Déploiement | Docker Compose sur la VM | ✅ |

## VM de déploiement

| Élément | Valeur |
|---|---|
| Système | Debian 13 (trixie) |
| Ressources | 16 vCPU, 11 Gio de RAM, 2 Gio de swap, 41 Go libres |
| GPU | aucun : Ollama tourne sur le processeur |
| Accès | SSH, uniquement depuis le réseau de l'école |
| Réseau | sortie Internet par le proxy de l'école |
| Ollama | ✅ dans le conteneur `ollama-config` uniquement, `ministral-3:3b` téléchargé dans le volume `ollama-data` |

### Installation faite (16/12)

1. Docker et Docker Compose v5 déjà présents ; `docker pull` passe le proxy.
2. Dépôt cloné dans `~/crevure-shop`, `.env` créé : mot de passe de la base et proxy (le même que celui de l'ancien service Ollama).
3. `docker compose up -d` : `postgres` et `ollama-config` sont « healthy ».
4. Modèle téléchargé dans le conteneur : `docker compose exec ollama-config ollama pull ministral-3:3b`.
5. Ollama installé hors Docker (premier test du modèle) désinstallé : tout passe par le conteneur.

6. `docker compose --profile app up -d --build` : `backend` et `frontend` tournent, l'appli répond sur `http://<IP de la VM>`.

### Déploiement automatique

La VM n'est pas joignable depuis Internet : c'est elle qui va chercher les nouveautés. Toutes les minutes, un timer systemd lance `scripts/deploy.sh`. Si `master` a changé sur GitHub, le script le récupère et relance `docker compose --profile app up -d --build`. Sinon, il ne fait rien.

Mise en place, une seule fois, sur la VM : `sh scripts/installer-deploiement.sh` (le proxy est lu dans le `.env`).

Seul le code fusionné dans `master` est déployé. Avant la fusion, la CI construit les images Docker, démarre l'appli (sans Ollama) et vérifie que `/api/composants` répond (job « Démarrage complet »).

Suivre les déploiements : `journalctl -u crevure-deploy -f`. Déployer tout de suite : `sudo systemctl start crevure-deploy`.

Performances mesurées de `ministral-3:3b` sur la VM : **16,8 tokens/s** en génération, **149 tokens/s** en lecture du prompt, environ 30 s pour une réponse de 360 tokens. D'où le streaming et les réponses courtes conseillés plus bas.

## Docker Compose

✅ Fichier `docker-compose.yml` à la racine. Les mots de passe et le proxy sont dans un fichier `.env`, jamais commité (modèle : `.env.example`).

| Service | Image | Rôle | Port vu depuis la VM | État |
|---|---|---|---|---|
| `postgres` | `pgvector/pgvector:pg17` (même image que la CI) | Base de données | `127.0.0.1:5432` (réglable : `POSTGRES_PORT`) | ✅ |
| `ollama-config` | `ollama/ollama:0.40.22` | Ollama et le modèle | aucun (interne) | ✅ |
| `backend` | construit depuis `backend/` | API Spring Boot | `8080` | ✅ |
| `frontend` | construit depuis `frontend/` (nginx) | React | `80` | ✅ |

Dans Compose, un conteneur joint un autre par son **nom de service** : le backend parle à `postgres:5432` et à `http://ollama-config:11434`. Ces adresses lui sont passées en variables d'environnement (`SPRING_DATASOURCE_URL`, `OLLAMA_URL`).

`backend` et `frontend` sont dans le profil `app` : ils ne démarrent qu'avec `--profile app`, ce qui permet de lancer la base et Ollama avant qu'il y ait du code.

### Lancer sur la VM

```bash
cp .env.example .env            # une fois, puis remplir les valeurs (proxy compris)
docker compose up -d            # base + Ollama
docker compose exec ollama-config ollama pull ministral-3:3b   # une fois, le modèle reste dans le volume
docker compose --profile app up -d --build   # + backend et frontend, quand ils existent
docker compose ps               # état des services
```

Les données de la base et le modèle sont gardés dans les volumes `postgres-data` et `ollama-data` entre deux redémarrages.

Pour le backend et le frontend, chaque équipe ajoute un `Dockerfile` dans son dossier. Le backend écoute sur le port 8080 et le frontend sur le port 80 dans son conteneur. Si vous changez un port, mettez à jour `docker-compose.yml` et ce tableau.

## Base de données

Responsable : GUITTET. 800 composants, 100 pour chacune des 8 catégories, insérés par `backend/src/main/resources/db/migration/V2__donnees_initial.sql`.

- **Prix** : en euros TTC, relevés chez TopAchat, date de chaque relevé dans `specs.prix_releve_le`.
- **Caractéristiques** : [BuildCores OpenDB](https://github.com/buildcores/buildcores-open-db), licence CC BY-NC-SA 4.0, version source 96839842, avec sélection et conversion au format du projet. Autres sources : TopAchat et `docyx/pc-part-dataset` (MIT).

Limites connues : `image_url` est vide partout, et la hauteur du ventirad comme la hauteur maximale acceptée par le boîtier sont seulement dans `specs`, sans colonne `compat_*`. Ça touche les règles de compatibilité.

Schéma : `backend/src/main/resources/db/migration/V1__schema_initial.sql` (GUITTET). Tables `categorie`, `composant` (avec les colonnes `compat_*` pour la compatibilité), `configuration` et `configuration_composant`.

- **Flyway** applique les scripts au démarrage du back et note dans la table `flyway_schema_history` ceux déjà passés. Un script appliqué ne se modifie plus : tout changement de structure passe par un nouveau fichier `V2__...sql`, `V3__...sql`.
- `V2__donnees_initial.sql` efface les anciennes pièces fictives puis insère le catalogue. `spring.flyway.ignore-migration-patterns` permet aux bases qui avaient passé l’ancien script `R__` de démarrer.
- Hibernate ne crée pas les tables : il vérifie seulement qu'elles correspondent aux classes Java (`ddl-auto=validate`).
- Une base créée avant Flyway (ancienne table `composant`) bloque le démarrage. Il faut la vider une fois : `docker compose --profile app down`, `docker volume rm crevure-shop_postgres-data`, puis relancer.

## Backend

Responsables : POURRE (Spring AI), HONG.

Squelette en place dans `backend/` (paquet `fr.crevure.shop`) :

| Route | État |
|---|---|
| `GET /api/composants?page=0&size=50` | ✅ les pièces, page par page (50 par défaut) |
| `GET /api/composants?type=cpu` | ✅ filtre optionnel sur le code de la catégorie (`cpu`, `video-card`…). Un type inconnu donne une page vide |
| `GET /api/composants/{id}` | ✅ détail d'une pièce, 404 si elle est introuvable, inactive ou sans prix |

La liste et le détail ne renvoient que les pièces **actives avec un prix** : le service `ServiceComposantImpl` écarte les autres. Chaque pièce porte un champ `type` (code de la catégorie) en plus de `categorie` (libellé).

Organisation du catalogue : `controllers` (routes et gestion des erreurs), `services` (règles), `repository` (accès à la base), `models/entities` (tables) et `dtos` (objets renvoyés en JSON).

**Format des erreurs** : pour toutes les routes, `/api/ia/prompt` comprise, `GlobalExceptionHandler` renvoie les requêtes invalides (400) et les ressources introuvables (404) au format standard `ProblemDetail` (`application/problem+json`). Exemple :

```json
{ "title": "Not Found", "status": 404, "detail": "Composant introuvable : 99", "instance": "/api/composants/99" }
```

Lancer sur un PC : base démarrée avec `docker compose up -d postgres`, puis `./mvnw spring-boot:run` dans `backend/`. Les identifiants par défaut sont ceux du `.env.example`.

Routes proposées (à valider par le groupe) :

| Route | Rôle |
|---|---|
| `POST /api/conseil/budget` | Besoin 1 : `{ "budget": 1000 }` |
| `POST /api/conseil/completer` | Besoin 2 : `{ "budget": 400, "pieces": [1, 2] }` |
| `POST /api/conseil/{reference}/affiner` | Affinage (hors v1, à valider par le groupe) : `{ "message": "moins cher", "budget": 1200, "pieces": [1, 2], "imposees": [] }`. Le modèle traduit la phrase, Java recalcule. L'historique est gardé par la session memory de Spring AI, en mémoire : il est perdu au redémarrage du backend |
| `POST /api/conseil/mot` | Réécrit « Le mot de l'IA » après un affinage : `{ "budget": 1200, "pieces": [1, 2], "imposees": [] }` → `{ "texte": "…" }` |

## IA : Spring AI et Ollama

### Dépendances Maven

Spring AI se gère avec son BOM, puis on ajoute le starter Ollama :

```xml
<dependencyManagement>
  <dependencies>
    <dependency>
      <groupId>org.springframework.ai</groupId>
      <artifactId>spring-ai-bom</artifactId>
      <version>2.1.0</version>
      <type>pom</type>
      <scope>import</scope>
    </dependency>
  </dependencies>
</dependencyManagement>

<dependencies>
  <dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-ollama</artifactId>
  </dependency>
</dependencies>
```

> À vérifier au moment de créer le projet : que Spring AI 2.1.0 accepte Spring Boot 4.2.0. La doc indique seulement que Spring AI 2.0.x va avec Spring Boot 4.0 et 4.1. Le plus simple est de générer le projet sur start.spring.io et de garder la version qu'il propose.

### Configuration (`application.properties`)

```properties
spring.ai.model.chat=ollama
spring.ai.ollama.base-url=${OLLAMA_URL:http://localhost:11434}
spring.ai.ollama.chat.model=ministral-3:3b

# Réponses plus stables et plus courtes : important pour la démo
spring.ai.ollama.chat.temperature=0.2
spring.ai.ollama.chat.num-predict=300

# On ne télécharge pas le modèle au démarrage du backend (voir ci-dessous)
spring.ai.ollama.init.pull-model-strategy=never
```

`OLLAMA_URL` permet d'utiliser la même configuration partout :

| Où tourne le backend | Valeur de `OLLAMA_URL` |
|---|---|
| Sur ton PC, avec un Ollama local | rien à mettre (`http://localhost:11434`) |
| Dans Docker Compose sur la VM | `http://ollama-config:11434` |

Dans Docker Compose, les conteneurs se joignent par leur nom de service : `ollama-config` pour Ollama.

Le conteneur `ollama-config` a son propre stockage : il faut y télécharger le modèle une fois, dans un volume pour le garder entre deux redémarrages :

```bash
docker compose exec ollama-config ollama pull ministral-3:3b
```

Le conteneur ne publie pas de port. Pour tester le modèle sur la VM : `docker compose exec ollama-config ollama run ministral-3:3b "Bonjour"`.

Le conteneur sort par le proxy pour télécharger le modèle. `0.0.0.0` doit rester dans `NO_PROXY`, sinon la vérification de santé part vers le proxy et le conteneur reste « unhealthy ».

### Appeler le modèle

```java
@Service
public class ConseilIaService {

    private final ChatClient chatClient;

    public ConseilIaService(ChatClient.Builder builder) {
        this.chatClient = builder
            .defaultSystem("""
                Tu es le conseiller de Crevure Shop. Tu choisis uniquement
                parmi les pièces fournies. Tu n'inventes ni pièce ni prix.
                Réponds en français, en 5 lignes maximum.
                """)
            .build();
    }

    public String conseiller(String demande, String piecesCandidates) {
        return chatClient.prompt()
            .user(u -> u.text("Demande : {demande}\nPièces disponibles :\n{pieces}")
                        .param("demande", demande)
                        .param("pieces", piecesCandidates))
            .call()
            .content();
    }
}
```

Rappel du principe (voir `CLAUDE.md`) : le backend choisit en base les pièces compatibles dans le budget, le modèle choisit et explique parmi elles, puis le backend vérifie le résultat. Ne jamais faire confiance à un prix ou à une pièce sortis du modèle.

Pour afficher la réponse au fur et à mesure (conseillé, une réponse complète prend 20 à 30 s sur la VM), remplacer `.call().content()` par `.stream().content()`, qui renvoie un `Flux<String>`.

## Frontend

Responsable : GUITTET. Squelette en place dans `frontend/` (React 19, Vite) : une page qui affiche toutes les pièces, 50 par page.

- Le navigateur appelle toujours `/api/...` sur le même serveur. En dev, Vite relaie vers `localhost:8080` (`vite.config.js`) ; en production, nginx relaie vers le service `backend` (`frontend/nginx.conf`). Pas de CORS à gérer.
- Lancer en dev : `npm install` puis `npm run dev` (http://localhost:5173), avec le backend lancé sur le PC.

## Tests et CI

- ✅ La CI GitHub compile et teste en Java 25 à chaque PR.
- Ollama ne tourne pas dans la CI. Un test qui appelle vraiment le modèle porte `@Tag("ollama")` : la CI l'ignore, on le lance sur un PC ou sur la VM (voir `CONTRIBUTING.md`).
- ❓ Outils et stratégie de test : à définir (GONFIANTINI).

## Points ouverts

- Règles de compatibilité entre composants
- Outils et stratégie de test

## Sources

- [Spring AI, Ollama Chat](https://docs.spring.io/spring-ai/reference/2.1/api/chat/ollama-chat.html)
- [Spring AI, Getting Started](https://docs.spring.io/spring-ai/reference/2.1/getting-started.html)
