#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."

for cmd in java javac openssl node npm curl; do
  command -v "$cmd" >/dev/null || { echo "Instale $cmd antes de continuar." >&2; exit 1; }
done

if [[ ! -f .env ]]; then
  password=$(openssl rand -hex 24)
  (umask 077 && printf 'DB_PASSWORD=%s\n' "$password" > .env)
fi
bash scripts/keys.sh
if [[ ${1:-} != --external ]]; then
  docker compose up -d --wait
fi

(cd user-service && ./mvnw -B -ntp -DskipTests package)
(cd notification-service && ../user-service/mvnw -f pom.xml -B -ntp -DskipTests package)
(cd frontend && npm ci --no-audit --no-fund)
