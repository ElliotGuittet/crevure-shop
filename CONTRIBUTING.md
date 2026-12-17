# Travailler à 5 sur crevure-shop

## À faire une fois, sur chaque PC

Après avoir cloné le dépôt (voir `README.md`), dans son dossier :

```bash
git config core.hooksPath .githooks
git config pull.rebase true
```

La première ligne arrête un push direct sur `master` dès ton PC, avec un message qui dit quoi faire. GitHub le refuse aussi, tant que le dépôt reste public.

## Les règles

GitHub impose les règles 1 à 4. Les autres dépendent de nous.

1. **Personne ne pousse sur `master`.** Tout passe par une pull request (PR).
2. **Une relecture avant de fusionner**, par quelqu'un d'autre que l'auteur.
3. **La vérification `CI` est verte** avant de fusionner.
4. **On fusionne avec « Squash and merge ».** Une PR donne un seul commit sur `master`.
5. **L'auteur fusionne sa PR** une fois approuvée.
6. **Une PR reste petite** : une tâche, une demi-journée maximum.
7. **Le contrat d'API ne change pas sans prévenir** : le front et le back en dépendent.
8. **Aucun mot de passe ni clé dans le dépôt** : il est public, tout le monde peut le lire. Si ça arrive, change le mot de passe : le supprimer dans un commit ne suffit pas, il reste dans l'historique.

Une PR attend ta relecture ? Passe-la avant ta propre tâche : quelqu'un est peut-être bloqué.

## Travailler avec Claude

Chacun utilise son Claude Code, connecté à son propre compte GitHub. Une fois par PC :

```bash
gh auth login
gh auth setup-git
gh api user --jq .login
```

La dernière commande doit afficher ton pseudo. Ouvre ensuite `claude` dans le dossier du projet.

| Étape | Qui | Commande |
| --- | --- | --- |
| Envoyer le travail et ouvrir la PR | L'auteur | `/proposer 12 pseudo-du-relecteur` (12 = issue) |
| Vérifier et donner son avis | Quelqu'un d'autre | `/relire 15` (15 = PR) |
| Fusionner | L'auteur | `/fusionner 15` |

Claude demande ton accord avant chaque envoi. L'avis part avec ton nom : lis le code avant de dire oui.

Une nouvelle modification après l'approbation annule celle-ci : il faut relire à nouveau.

## Le cycle d'une tâche, à la main

1. Prends une issue dans le tableau, assigne-la-toi et passe-la en « In Progress ».
2. Pars d'un `master` à jour :

   ```bash
   git switch master
   git pull
   git switch -c feat/moteur-regles
   ```

3. Code, puis enregistre par petites étapes :

   ```bash
   git add .
   git commit -m "feat(moteur): ajoute la règle RG5"
   git push -u origin feat/moteur-regles
   ```

   La branche n'existe que sur ton PC jusqu'au premier `push`, qui la crée sur GitHub. Rien à créer à la main sur le site.

4. Ouvre la PR avec le lien que `git push` affiche. Écris `Closes #12` dans la description : l'issue se fermera à la fusion.
5. Demande une relecture. Pour corriger : reste sur ta branche, `git add .`, `git commit`, `git push` ; la PR se met à jour.
6. CI verte et PR approuvée : « Squash and merge ». Puis reviens sur `master` :

   ```bash
   git switch master
   git pull
   git branch -d feat/moteur-regles
   ```

## Nommer les branches et les commits

Branche : `type/sujet-court`. Commit et titre de PR : `type(partie): description en français, verbe au présent`.

| Type | Pour | Exemple |
| --- | --- | --- |
| `feat` | Nouvelle fonction | `feat(front): affiche la config générée` |
| `fix` | Correction de bug | `fix(ia): lit le budget écrit en lettres` |
| `test` | Tests seulement | `test(moteur): vérifie la règle RG4` |
| `docs` | README, guide | `docs: explique le lancement` |
| `chore` | Outils, dépendances | `chore: met à jour docker-compose` |

Le titre de la PR devient le message du commit sur `master` : soigne-le.

## Qui relit quoi

Demande de préférence la relecture au responsable de la partie modifiée. Les rôles sont dans `CLAUDE.md`, section « Équipe ». Si le responsable est l'auteur de la PR, demande à quelqu'un d'autre.

## Relire une PR

- Est-ce que ça fait ce que dit l'issue ?
- Est-ce que je comprends le code ?
- Est-ce que ça touche au contrat d'API ou au dossier de quelqu'un d'autre ?

Commente ce qui est à corriger avec « Request changes », sinon « Approve ». Les détails de style ne bloquent pas une fusion.

## En cas de conflit

```bash
git switch master
git pull
git switch feat/ma-tache
git merge master
```

Ouvre les fichiers en conflit dans IntelliJ, choisis quoi garder, puis :

```bash
git add .
git commit
git push
```

Si tu hésites, appelle l'auteur de l'autre modification avant de choisir.

## Documentation et suivi

- **Avancement** : le [board du projet](https://github.com/users/ElliotGuittet/projects/1) fait foi. Une carte par tâche, préfixée par le nom de son responsable. Déplace ta carte en « In Progress » quand tu commences ; puis en « Done » à la fusion de ta PR (automatique si la carte est une issue et que ta PR contient `Closes #numéro`). Personne n'invente de tâche pour un autre membre.
- **Documentation technique** : `docs/architecture.md` décrit l'architecture, les versions, Docker Compose et la configuration (dont Ollama). Mets-la à jour dans la PR qui change une de ces informations.
- **Archivage** : tout est archivé, y compris les prompts, pour montrer le travail aux instructeurs. On ne supprime et on n'écrase jamais un prompt archivé.

## Les tests et Ollama

Ollama ne tourne pas dans les vérifications GitHub. Un test qui appelle vraiment le modèle doit porter `@Tag("ollama")` : il est alors ignoré par la CI et se lance sur ton PC.
