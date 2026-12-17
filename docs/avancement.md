# Avancement du projet

Mis à jour le 17/12/2026. Rendu : oral et démo le **vendredi 18/12/2026**.

🟢 fait · 🟡 en cours · ⚪ pas commencé

## Tableau de bord

| Membre | Rôle | Avancement | Fait |
|---|---|---|:---:|
| [GONFIANTINI](#gonfiantini) | Architecture, déploiement automatisé, tests | 🟢🟢🟢🟢🟢🟢🟢🟢🟢🟢🟢🟢🟢🟡⚪ | 13/15 |
| [POURRE](#pourre) | Spring AI et backend | 🟢⚪ | 1/2 |
| [HONG](#hong) | Backend, veille techno | 🟢⚪ | 1/2 |
| [GUITTET](#guittet) | Base de données et frontend | 🟢🟢⚪⚪ | 2/4 |
| [VASSET](#vasset) | Qualité du code, principes SOLID | ⚪ | 0/1 |

## GONFIANTINI

*Architecture, déploiement automatisé, tests*

```mermaid
flowchart TB
  classDef fait fill:#c8e6c9,stroke:#2e7d32,color:#1b5e20
  classDef encours fill:#fff3c4,stroke:#f9a825,color:#6d4c00
  classDef afaire fill:#eeeeee,stroke:#9e9e9e,color:#424242
  G0["🟢 Choisir les technologies : Java 25, Spring, PostgreSQL, Docker Compose, React"]:::fait
  G1["🟢 Installer Ollama sur la VM et configurer le proxy"]:::fait
  G2["🟢 Tester ministral-3:3b : 16,8 tokens/s, modèle retenu"]:::fait
  G3["🟢 Schéma d'architecture et parcours IA"]:::fait
  G4["🟢 Passer la CI en Java 25"]:::fait
  G5["🟢 Tableau d'avancement"]:::fait
  G9["🟢 Documentation technique"]:::fait
  G10["🟢 Nettoyer CONTRIBUTING.md"]:::fait
  G6["🟢 Docker Compose : backend, frontend, PostgreSQL"]:::fait
  G11["🟢 Pile readAll : back, front, données fictives"]:::fait
  G12["🟢 Installer la pile sur la VM"]:::fait
  G7["🟢 Déploiement automatisé sur la VM"]:::fait
  G13["🟢 Barre de prompt pour tester Spring AI et Ollama"]:::fait
  G14["🟡 Brancher le back sur le schéma de GUITTET avec Flyway"]:::encours
  G8["⚪ Outils et stratégie de test"]:::afaire
  G0 ~~~ G1 ~~~ G2 ~~~ G3 ~~~ G4 ~~~ G5 ~~~ G9 ~~~ G10 ~~~ G6 ~~~ G11 ~~~ G12 ~~~ G7 ~~~ G13 ~~~ G14 ~~~ G8
```

| Statut | Tâche | Trace |
|:---:|---|---|
| 🟢 | Choisir les technologies : Java 25, Spring, PostgreSQL, Docker Compose, React | PR #2 |
| 🟢 | Installer Ollama sur la VM et configurer le proxy | VM |
| 🟢 | Tester ministral-3:3b : 16,8 tokens/s, modèle retenu | PR #4 |
| 🟢 | Schéma d'architecture et parcours IA | PR #3 |
| 🟢 | Passer la CI en Java 25 | PR #4 |
| 🟢 | Tableau d'avancement | PR #5 |
| 🟢 | Documentation technique de l'architecture (`docs/architecture.md`) | PR #5 |
| 🟢 | Nettoyer `CONTRIBUTING.md` : règles seulement, sans doublon avec `CLAUDE.md` (demande de POURRE) | PR #6 |
| 🟢 | Docker Compose : PostgreSQL, Ollama, backend et frontend | PR #7 |
| 🟢 | Pile readAll : backend `GET /api/composants`, page React, Dockerfiles, 15 pièces fictives en attendant l’import des composants | PR #8 |
| 🟢 | Installer la pile sur la VM : base, Ollama, back et front tournent | PR #9 |
| 🟢 | Déploiement automatisé sur la VM : timer systemd qui redéploie quand master change | PR #10 |
| 🟢 | Barre de prompt pour tester Spring AI et Ollama de bout en bout | PR #11 |
| 🟡 | Brancher le back sur le schéma de GUITTET avec Flyway | PR en cours |
| ⚪ | Outils et stratégie de test |  |

## POURRE

*Spring AI et backend*

```mermaid
flowchart TB
  classDef fait fill:#c8e6c9,stroke:#2e7d32,color:#1b5e20
  classDef encours fill:#fff3c4,stroke:#f9a825,color:#6d4c00
  classDef afaire fill:#eeeeee,stroke:#9e9e9e,color:#424242
  P0["🟢 Config GitHub : CI, règles, modèles, hook anti-push"]:::fait
  P1["⚪ Brancher Spring AI sur Ollama"]:::afaire
  P0 ~~~ P1
```

| Statut | Tâche | Trace |
|:---:|---|---|
| 🟢 | Config GitHub : CI, règles, modèles, hook anti-push | PR #1 |
| ⚪ | Brancher Spring AI sur Ollama |  |

## HONG

*Backend, veille techno*

```mermaid
flowchart TB
  classDef fait fill:#c8e6c9,stroke:#2e7d32,color:#1b5e20
  classDef encours fill:#fff3c4,stroke:#f9a825,color:#6d4c00
  classDef afaire fill:#eeeeee,stroke:#9e9e9e,color:#424242
  H0["🟢 README : technologies et fonctionnalités"]:::fait
  H1["⚪ Backend (tâches à découper)"]:::afaire
  H0 ~~~ H1
```

| Statut | Tâche | Trace |
|:---:|---|---|
| 🟢 | README : technologies et fonctionnalités | commit MAJ du README.md |
| ⚪ | Backend (tâches à découper) |  |

## GUITTET

*Base de données et frontend*

```mermaid
flowchart TB
  classDef fait fill:#c8e6c9,stroke:#2e7d32,color:#1b5e20
  classDef encours fill:#fff3c4,stroke:#f9a825,color:#6d4c00
  classDef afaire fill:#eeeeee,stroke:#9e9e9e,color:#424242
  G0["🟢 Création du dépôt"]:::fait
  G1["🟢 Structure de la base PostgreSQL"]:::fait
  G2["⚪ Import des composants (composants.json)"]:::afaire
  G3["⚪ Frontend React"]:::afaire
  G0 ~~~ G1 ~~~ G2 ~~~ G3
```

| Statut | Tâche | Trace |
|:---:|---|---|
| 🟢 | Création du dépôt | commit initial |
| 🟢 | Structure de la base PostgreSQL | V1__schema_initial.sql |
| ⚪ | Import des composants (composants.json) |  |
| ⚪ | Frontend React |  |

## VASSET

*Qualité du code, principes SOLID*

```mermaid
flowchart TB
  classDef fait fill:#c8e6c9,stroke:#2e7d32,color:#1b5e20
  classDef encours fill:#fff3c4,stroke:#f9a825,color:#6d4c00
  classDef afaire fill:#eeeeee,stroke:#9e9e9e,color:#424242
  V0["⚪ Relecture qualité, dès les premières PR de code"]:::afaire
```

| Statut | Tâche | Trace |
|:---:|---|---|
| ⚪ | Relecture qualité, dès les premières PR de code |  |

## Comment le tenir à jour

Chaque membre met à jour sa partie dans la PR de sa tâche : ⚪ → 🟡 quand il commence, 🟡 → 🟢 à la fusion. Dans le schéma, change aussi la classe du nœud (`afaire`, `encours`, `fait`). Les tâches « à découper » seront précisées par leur responsable.
