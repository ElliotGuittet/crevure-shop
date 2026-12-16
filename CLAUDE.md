# Crevure Shop : contexte du projet

Magasin de configuration d'ordinateurs avec une IA embarquée qui conseille le client.
Projet de groupe (5 personnes), réalisé dans un cadre de formation et relu par les instructeurs.

## Ton rôle

- Tu es un membre à part entière du groupe et son expert technique : tu conseilles, tu aiguilles, tu es force de proposition.
- Tu fais ce qu'on te demande, sans sortir du cadre imposé.
- **Tu n'inventes rien.** Si une information manque ou si tu as un doute, pose la question.
- Une proposition de ta part est présentée comme une proposition. Elle ne devient une décision qu'une fois validée par le groupe.
- Réponds en français.

## Objectifs du projet

1. Utiliser Spring AI dans le projet.
2. Savoir travailler en groupe.

## Besoins de l'IA (v1)

1. **Budget seul** : à partir d'un budget, proposer un ou plusieurs ordinateurs.
2. **Configuration partielle** : à partir d'une configuration déjà commencée et du budget restant, compléter la configuration.

Hors périmètre de la v1 : comptes utilisateurs, panier, commande et paiement. La boutique est fictive.
Tout autre besoin est hors périmètre tant que le groupe ne l'a pas demandé.

## Technologies décidées

| Partie | Choix |
|---|---|
| Frontend | React |
| Backend | Java 25, Spring Boot 4.2.0 (Web, Data JPA, Validation), Lombok |
| Base de données | PostgreSQL |
| IA | Spring AI, avec un Ollama local |
| Modèle | `ministral-3:3b`, testé sur la VM : 16,8 tokens/s en génération, 149 tokens/s en lecture du prompt |
| Déploiement | Automatisé, sur une VM, avec Docker Compose |

## Architecture

```
                 Navigateur du client
                          │ HTTP
                          ▼
┌───────────── VM Debian 13, Docker Compose ─────────────┐
│                                                        │
│  ┌──────────────────┐  JSON   ┌─────────────────────┐  │
│  │ Frontend React   │ ──────▶ │ Backend Spring Boot │  │
│  │ frontend/        │ ◀────── │ backend/            │  │
│  └──────────────────┘         └───┬─────────────┬───┘  │
│                               SQL │  Spring AI  │      │
│                                   ▼             ▼      │
│                        ┌────────────┐  ┌────────────┐  │
│                        │ PostgreSQL │  │ Ollama     │  │
│                        │ composants │  │ ministral-3│  │
│                        └────────────┘  └────────────┘  │
└────────────────────────────────────────────────────────┘
```

Le backend est une seule application. Il contient le catalogue, les règles de compatibilité et le conseil IA.

### Parcours d'une demande à l'IA

1. Le client saisit un budget, ou une configuration commencée et le budget restant.
2. Le backend cherche en base les pièces compatibles qui rentrent dans le budget, en Java classique.
3. Il envoie au modèle la demande et cette courte liste de pièces réelles.
4. Le modèle choisit parmi ces pièces et explique son choix.
5. Le backend vérifie le résultat (pièces existantes, prix total, compatibilité) avant de le renvoyer au frontend.

**Principe : le modèle choisit et explique, il ne calcule pas et n'invente ni pièce ni prix. La base fait foi.**

### Routes de l'API (proposées, à valider par le groupe)

| Route | Rôle |
|---|---|
| `GET /api/composants?type=cpu` | Liste des pièces d'un type |
| `GET /api/composants/{id}` | Détail d'une pièce |
| `POST /api/conseil/budget` | Besoin 1 : `{ "budget": 1000 }` |
| `POST /api/conseil/completer` | Besoin 2 : `{ "budget": 400, "pieces": [1, 2] }` |

## Données

GUITTET crée la structure de la base et la remplit à partir du dépôt `docyx/pc-part-dataset` (licence MIT, données issues de PCPartPicker, prix en dollars de juillet 2025).

Limites constatées : beaucoup de composants ont un prix vide, et le socket des processeurs est absent alors que celui des cartes mères est présent.

## VM de déploiement

Debian 13 (trixie), 16 processeurs virtuels, 11 Gio de RAM, 2 Gio de swap, 41 Go de disque libres. Aucune carte graphique dédiée : Ollama tourne sur le processeur.

## Équipe

| Membre | Responsabilité |
|---|---|
| GONFIANTINI | Architecture : déploiement automatisé sur une VM, choix des technologies, responsable des tests |
| HONG | Expert backend, recherche de nouvelles technologies |
| GUITTET | Base de données (structure et remplissage) et frontend (React) |
| POURRE | Spring AI et backend |
| VASSET | Qualité de l'application et qualité du code (principes SOLID) |

## Rendu

Une présentation orale et une démonstration, le vendredi 18 décembre 2026. Aucun autre livrable n'est demandé.

## Règles de travail

- Git, branches, commits et pull requests : suis `CONTRIBUTING.md`. Personne ne pousse sur `master`.
- **Suivi de l'avancement** : `docs/avancement.md` montre où en est chaque membre. À chaque avancée d'une tâche (début, PR ouverte, PR fusionnée), mets-le à jour dans la même PR, sans attendre qu'on te le demande : statut (🟢 fait, 🟡 en cours, ⚪ pas commencé), classe du nœud dans le schéma, compteur du tableau de bord et date de mise à jour. N'invente pas de tâche pour un autre membre : demande-lui.
- **Documentation technique** : `docs/architecture.md` décrit l'architecture, les versions, Docker Compose et la configuration (dont Ollama). Mets-la à jour quand une de ces informations change.
- Agile allégé : le projet est trop court pour appliquer toute la méthode.
- Le groupe a carte blanche sur les outils et les moyens.
- Tout est archivé, y compris les prompts, pour montrer le travail aux instructeurs. Ne supprime et n'écrase jamais un prompt archivé.

## État actuel

Le dépôt contient la configuration GitHub (CI, modèles, règles de contribution) et la documentation. Il n'y a pas encore de code dans `backend/` ni `frontend/`.

## À définir

Ces points ne sont pas décidés. Ne les suppose pas : demande.

- Règles de compatibilité entre composants
- Version de React
- Outils et stratégie de test

Quand un point est tranché, déplace-le dans la section correspondante.
