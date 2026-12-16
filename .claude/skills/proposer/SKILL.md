---
name: proposer
description: Teste le travail en cours, le pousse sur une branche et ouvre la pull request
argument-hint: "[numéro d'issue] [relecteur]"
disable-model-invocation: true
---

Propose le travail en cours à l'équipe. Indications : $ARGUMENTS

1. Lance `gh api user --jq .login` et dis avec quel compte tu agis. Si `gh` n'est pas connecté, arrête-toi et demande à la personne de lancer `gh auth login`.
2. Regarde `git status` et les modifications. Si on est sur `master`, crée une branche `type/sujet-court`.
3. Signale tout mot de passe, clé ou fichier étranger à la tâche, et arrête-toi tant que ce n'est pas réglé.
4. Lance les tests des parties modifiées : `bash ./mvnw verify -DexcludedGroups=ollama` dans `backend/`, `npm run build` dans `frontend/`. S'ils échouent, n'envoie rien et montre l'erreur.
5. Montre les fichiers concernés, le message de commit, le titre et la description prévus. Attends l'accord.
6. Fais le commit, puis pousse la branche.
7. Ouvre la pull request vers `master` avec `gh pr create`, en suivant `.github/pull_request_template.md`. Mets `Closes #numéro` si l'issue est connue. Ne coche que ce qui a vraiment été vérifié.
8. Si un relecteur est donné, ajoute `--reviewer pseudo`. Ce ne peut pas être l'auteur.
9. Donne le lien, et la commande à lancer par le relecteur : `/relire numéro`.
