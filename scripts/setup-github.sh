#!/usr/bin/env bash
# Configure le dépôt GitHub : fusion, étiquettes, jalons, issues, tableau, règles.
# À lancer par le propriétaire du dépôt. Peut être relancé : ce qui existe déjà est gardé.
#
#   gh auth login
#   gh auth refresh -s project
#   bash scripts/setup-github.sh
set -euo pipefail

DEPOT="${DEPOT:-ElliotGuittet/crevure-shop}"
PROPRIETAIRE="${DEPOT%%/*}"
TABLEAU="crevure-shop"
DOSSIER="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

# titre | étiquettes | jalon | c'est fini quand
TACHES=$(cat <<'FIN'
Valider le contrat d'API et les noms des classes partagées|intégration|Jour 1|Les 5 ont validé les routes, le JSON et les codes d'erreur du dossier de conception.
Créer le schéma SQL et les entités des composants|données|Jour 1|Flyway crée les tables et les entités JPA se chargent au démarrage.
Remplir gpu_ref.csv et cpu_ref.csv|données|Jour 1|Chaque carte graphique a ses watts et son score, chaque processeur a son score.
Importer le dataset filtré et chercher des composants|données|Jour 1|GET /api/composants renvoie au plus 20 pièces de la catégorie demandée.
Coder les règles RG1 à RG8 avec leurs tests|moteur|Jour 1|Chaque règle a un test qui passe et un test qui refuse.
Coder l'algorithme sur des pièces de test|moteur|Jour 1|Un budget donne une config compatible, ou le budget minimum nécessaire.
Brancher Spring AI sur Ollama et traduire le prompt en critères|ia|Jour 1|« PC gamer à 1200 €, plutôt AMD » remplit budget, usage et marqueCpu.
Traduire un message du chat en ajustement|ia|Jour 1|« moins cher » et « 64 Go de RAM » renvoient seulement les critères qui changent.
Créer le projet React et l'écran du prompt|front|Jour 1|On écrit une phrase et on voit une config venant d'une fausse réponse JSON.
Créer l'écran des composants possédés|front|Jour 1|On cherche une pièce, on l'ajoute et on peut la retirer.
Préparer docker-compose et les fausses réponses JSON|intégration|Jour 1|Les 5 lancent PostgreSQL avec docker compose up -d, et le front a ses exemples.
Afficher la config générée|front|Jour 1|Les pièces, le total, les avertissements et les pièces possédées s'affichent.
Corriger les données et les cas limites|données|Jour 2|Aucune pièce sans prix, sans socket ou sans watts n'est proposée.
Préparer les données de démo|données|Jour 2|Les demandes prévues pour la démo donnent toujours une config correcte.
Brancher le moteur sur la vraie base|moteur|Jour 2|POST /api/configs renvoie une config construite avec le catalogue importé.
Régler les poids par usage|moteur|Jour 2|Le processeur reste sous 25 % du budget en jeu, et les alimentations douteuses sont exclues.
Écrire l'explication de la config et gérer l'IA indisponible|ia|Jour 2|L'explication ne cite que les pièces de la config. Sans Ollama, l'API renvoie 503 IA_INDISPONIBLE.
Tester 20 phrases réelles|ia|Jour 2|Les 20 phrases et leurs critères attendus sont dans un test marqué ollama.
Brancher l'écran de demande sur l'API|front|Jour 2|Les deux modes, prompt et pièces possédées, appellent le vrai back.
Gérer les erreurs et le chargement|front|Jour 2|Chaque code d'erreur du contrat affiche un message clair.
Ajouter le chat d'ajustement|front|Jour 2|Un message affiche la nouvelle config à la place de la précédente.
Écrire le README et répéter la démo|intégration|Jour 2|Quelqu'un lance le projet en suivant seulement le README.
Ajouter session memory au chat|ia,bonus|Jour 2|« encore un peu moins cher » tient compte du message précédent.
Ajouter le RAG sur des fiches de conseils|ia,bonus|Jour 2|qwen3 répond à « combien de RAM pour jouer ? » avec une de vos fiches.
FIN
)

echo "== Dépôt $DEPOT"
gh repo view "$DEPOT" --json name >/dev/null

echo "== Réglages de fusion"
if gh repo edit "$DEPOT" --enable-squash-merge --enable-merge-commit=false \
  --enable-rebase-merge=false --delete-branch-on-merge --enable-issues --enable-projects; then
  echo "Squash seulement, branches supprimées après la fusion."
else
  echo "Refusé : seul le propriétaire peut changer ces réglages. On continue."
fi

echo "== Étiquettes"
while IFS='|' read -r nom couleur description; do
  gh label create "$nom" --repo "$DEPOT" --color "$couleur" --description "$description" --force
done <<'FIN'
données|1D76DB|Dataset, schéma SQL, import
moteur|5319E7|Règles et algorithme
ia|D93F0B|Spring AI, Ollama, qwen3
front|0E8A16|React
intégration|FBCA04|Dépôt, Docker, contrat d'API, démo
bloqué|B60205|Attend quelqu'un ou une décision
bonus|C5DEF5|Seulement si le reste est fini
FIN

echo "== Jalons"
jalons=$(gh api "repos/$DEPOT/milestones?state=all" --jq '.[].title')
for jalon in "Jour 1" "Jour 2"; do
  if ! grep -Fxq -- "$jalon" <<<"$jalons"; then
    gh api "repos/$DEPOT/milestones" -f title="$jalon" --silent
  fi
done

echo "== Tableau"
numero=$(gh project list --owner "$PROPRIETAIRE" --limit 100 --format json \
  --jq ".projects[] | select(.title == \"$TABLEAU\") | .number")
if [ -z "$numero" ]; then
  numero=$(gh project create --owner "$PROPRIETAIRE" --title "$TABLEAU" --format json --jq '.number')
fi
gh project link "$numero" --owner "$PROPRIETAIRE" --repo "$DEPOT"

echo "== Issues"
issues=$(gh issue list --repo "$DEPOT" --state all --limit 500 --json title,url \
  --jq '.[] | "\(.title)|\(.url)"')
while IFS='|' read -r titre etiquettes jalon fini; do
  url=$(awk -F'|' -v t="$titre" '$1 == t { print $2; exit }' <<<"$issues")
  if [ -z "$url" ]; then
    url=$(gh issue create --repo "$DEPOT" --title "$titre" --label "$etiquettes" \
      --milestone "$jalon" --body "**C'est fini quand**

- [ ] $fini" </dev/null)
    echo "+ $titre"
  fi
  gh project item-add "$numero" --owner "$PROPRIETAIRE" --url "$url" </dev/null >/dev/null
done <<<"$TACHES"

echo "== Protection de master"
if regles=$(gh api "repos/$DEPOT/rulesets" --jq '.[].name' 2>/dev/null); then
  if grep -Fxq "Protection de master" <<<"$regles"; then
    echo "Déjà active."
  elif gh api "repos/$DEPOT/rulesets" --method POST \
    --input "$DOSSIER/../.github/ruleset-master.json" --silent; then
    echo "Activée."
  else
    echo "Refusée par GitHub : voir le message ci-dessus."
  fi
else
  echo "Indisponible : il faut un dépôt public, ou GitHub Pro sur le compte $PROPRIETAIRE."
  echo "En attendant, chacun active le blocage local : git config core.hooksPath .githooks"
  echo "Après le passage à Pro, relance ce script."
fi

echo "== Terminé. Invite l'équipe dans le tableau : projet > ... > Settings > Manage access"
