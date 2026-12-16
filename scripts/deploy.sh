#!/bin/sh
set -eu
cd "$(dirname "$0")/.."

git fetch -q origin master
[ "$(git rev-parse HEAD)" = "$(git rev-parse origin/master)" ] && exit 0

git merge -q --ff-only origin/master
docker compose --profile app up -d --build --remove-orphans
docker image prune -f >/dev/null
echo "Déployé : $(git log -1 --format='%h %s')"
