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

mkdir -p .local
pids=()
cleanup() {
  trap - EXIT INT TERM
  for pid in "${pids[@]}"; do kill "$pid" 2>/dev/null || true; done
  wait || true
  echo "Aplicações encerradas. Para parar a infraestrutura local, use docker compose down."
}
trap cleanup EXIT
trap 'exit 130' INT TERM

(cd user-service && exec java -jar target/user-service-1.0.0.jar) >.local/user.log 2>&1 &
pids+=("$!")
(cd notification-service && exec java -jar target/notification-service-1.0.0.jar) >.local/notification.log 2>&1 &
pids+=("$!")

echo "Aguardando as APIs. Acompanhe com tail -f .local/*.log"
for i in {1..90}; do
  if ! kill -0 "${pids[0]}" 2>/dev/null || ! kill -0 "${pids[1]}" 2>/dev/null; then
    echo "Uma API encerrou durante a inicialização. Confira .local/*.log." >&2
    exit 1
  fi
  if curl -fsS --max-time 3 http://127.0.0.1:8080/v3/api-docs >/dev/null 2>&1 &&
     curl -fsS --max-time 3 http://127.0.0.1:8081/v3/api-docs >/dev/null 2>&1; then
    (cd frontend && exec node node_modules/vite/bin/vite.js) &
    pids+=("$!")
    wait -n
    exit $?
  fi
  sleep 1
done
echo "Tempo de inicialização excedido. Consulte .local/*.log." >&2
exit 1
