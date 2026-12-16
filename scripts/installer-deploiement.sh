#!/bin/sh
set -eu
DEPOT="$(cd "$(dirname "$0")/.." && pwd)"
UTILISATEUR="$(stat -c %U "$DEPOT")"

sudo tee /etc/systemd/system/crevure-deploy.service >/dev/null <<UNIT
[Unit]
Description=Déploie Crevure Shop si master a changé
After=docker.service network-online.target

[Service]
Type=oneshot
User=$UTILISATEUR
WorkingDirectory=$DEPOT
EnvironmentFile=$DEPOT/.env
ExecStart=/bin/sh $DEPOT/scripts/deploy.sh
UNIT

sudo tee /etc/systemd/system/crevure-deploy.timer >/dev/null <<UNIT
[Unit]
Description=Vérifie master toutes les minutes

[Timer]
OnBootSec=1min
OnUnitActiveSec=1min

[Install]
WantedBy=timers.target
UNIT

sudo systemctl daemon-reload
sudo systemctl enable --now crevure-deploy.timer
echo "Déploiement automatique actif. Suivi : journalctl -u crevure-deploy -f"
