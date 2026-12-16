# Crevure Shop

Application de vente de config PC.

Crevure Shop permet aux utilisateurs de composer leur propre configuration PC en fonction de leurs besoins. Grâce à une intelligence artificielle, l'application peut recommander des composants adaptés au budget de l'utilisateur ou compléter une configuration à partir des composants qu'il possède déjà.

# Technologies utilisés

## Backend

- Java JDK 25
- Spring Boot 4.2.0
- Spring Web
- Spring Data JPA
- Spring Validation
- Lombok
- Spring AI (Ollama)
- PostgreSQL : base de données relationnelle.

## Frontend

- React : création de l'interface utilisateur.

## Intelligence artificielle

- Spring AI : intégration de l'IA dans le backend Spring Boot.
- Ollama : exécution locale des modèles d'intelligence artificielle.
    - Ministral 3 (3B) : modèle ministral-3:3b.
    - Qwen 3 (4B) : modèle qwen3:4b.

# Fonctionnalités principales

## Recommandation selon un budget

L'utilisateur renseigne le budget qu'il souhaite consacrer à sa configuration PC.

L'intelligence artificielle analyse ce budget et recommande une sélection de composants adaptés, en tenant compte de leur compatibilité et de leur rapport qualité/prix.

## Complétion d'une configuration existante

L'utilisateur indique les composants qu'il possède déjà.

L'intelligence artificielle analyse les composants renseignés et recommande les éléments manquants afin de constituer une configuration PC cohérente et compatible.

# Mise en place

## 1. Récupération du projet

Clonez le dépôt Git :

```bash
git clone https://github.com/ElliotGuittet/crevure-shop.git
cd crevure-shop
```
## 2. Lancer l'application (Docker Desktop)

Une seule fois :

```powershell
Copy-Item .env.example .env
docker compose up -d
docker compose exec ollama-config ollama pull ministral-3:3b
```

Ensuite, à chaque fois :

```powershell
docker compose --profile app up -d --build
```

L'application est sur http://localhost (l'API sur http://localhost:8080/api/composants).
Pour tout arrêter : `docker compose --profile app down`.

## 3. Développer

Pour coder sans reconstruire les images, lancer seulement la base (`docker compose up -d postgres`), puis :

- backend : `./mvnw spring-boot:run` dans `backend/` (JDK 25) ;
- frontend : `npm install` puis `npm run dev` dans `frontend/` (Node 24), sur http://localhost:5173.

Détails : `docs/architecture.md`. Règles de travail : `CONTRIBUTING.md`.
