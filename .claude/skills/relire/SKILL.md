---
name: relire
description: Relit la pull request d'un autre membre de l'équipe, puis envoie l'avis avec le compte du relecteur
argument-hint: "<numéro de PR>"
disable-model-invocation: true
---

Relis la pull request $ARGUMENTS.

1. Compare `gh api user --jq .login` avec l'auteur donné par `gh pr view <numéro> --json author,title,body,headRefOid,files,reviewDecision`. Si c'est la même personne, arrête-toi : quelqu'un d'autre doit relire.
2. Lis le diff avec `gh pr diff`, l'issue liée, et l'état des vérifications avec `gh pr checks`. Ouvre les fichiers autour si le diff ne suffit pas.
3. Cherche, dans cet ordre :
   - un bug, un cas limite oublié, ou une différence avec ce que demande l'issue
   - une règle métier ou le contrat d'API qui change sans être annoncé
   - un mot de passe, une clé, ou une entrée utilisateur non contrôlée
   - un comportement important sans test
4. Présente à la personne : ce que fait la pull request en 2 ou 3 phrases, puis les problèmes avec fichier, ligne et conséquence. Sépare ce qui bloque de ce qui est facultatif. Dis ce que tu n'as pas pu vérifier.
5. Pose une ou deux questions sur le code, pour que la relecture soit aussi la sienne.
6. Demande sa décision : approuver, demander des corrections, ou seulement commenter. Ne décide pas à sa place.
7. Avant d'envoyer, revérifie `headRefOid`. S'il a changé, relis les nouveautés.
8. Montre le texte de l'avis puis envoie-le avec `gh pr review` et `--approve`, `--request-changes` ou `--comment`.

Ne modifie pas la branche de l'auteur et ne fusionne pas.
