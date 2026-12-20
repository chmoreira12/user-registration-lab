#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
export LAB_UID=$(id -u)
export LAB_GID=$(id -g)
if [[ ! -f .env ]]; then
  password=$(openssl rand -hex 24)
  (umask 077 && printf 'DB_PASSWORD=%s\n' "$password" > .env)
fi
files=(-f compose.yaml -f compose.apps.yaml)
if [[ -f compose.monitoring.yaml ]]; then files+=(-f compose.monitoring.yaml); fi
compose() { docker compose "${files[@]}" "$@"; }

case "${1:-up}" in
  up)
    bash scripts/keys.sh
    compose up -d --build --wait
    echo "Registro em http://127.0.0.1:8088"
    ;;
  ps) compose --profile '*' ps ;;
  logs) shift; compose --profile '*' logs -f "$@" ;;
  down) compose --profile '*' down ;;
  smoke) LAB_URL=http://127.0.0.1:8088 python3 scripts/smoke.py ;;
  *) echo "Use up, ps, logs, smoke ou down." >&2; exit 2 ;;
esac
