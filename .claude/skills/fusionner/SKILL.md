---
name: fusionner
description: Vérifie qu'une pull request est approuvée et verte, puis la fusionne avec le compte de son auteur
argument-hint: "<numéro de PR>"
disable-model-invocation: true
---

Fusionne la pull request $ARGUMENTS.

1. Lance `gh api user --jq .login` et `gh pr view <numéro> --json author,title,state,isDraft,headRefOid,mergeable,mergeStateStatus,reviewDecision,latestReviews`, puis `gh pr checks <numéro>`.
2. Vérifie tout ceci :
   - la pull request est ouverte et n'est pas un brouillon
   - au moins une approbation vient de quelqu'un d'autre que l'auteur
   - personne n'a de demande de corrections en attente
   - la vérification `CI` est verte
   - il n'y a pas de conflit
3. S'il manque quelque chose, dis quoi et qui peut le débloquer, puis arrête-toi. En cas de conflit, propose de fusionner `master` dans la branche : il faudra ensuite une nouvelle approbation.
4. Si la personne connectée n'est pas l'auteur, signale-le : chez nous, l'auteur fusionne.
5. Montre le titre, qui a approuvé et l'état des vérifications. Attends l'accord.
6. Lance `gh pr merge <numéro> --squash --delete-branch --match-head-commit <headRefOid>`.
7. Confirme avec `gh pr view <numéro> --json state`, puis remets `master` à jour avec `git switch master` et `git pull`.
