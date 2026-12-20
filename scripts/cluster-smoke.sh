#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
mkdir -p .local
port=${SMOKE_PORT:-18088}
kubectl --context registration -n registration port-forward service/frontend "$port:8080" >.local/forward.log 2>&1 &
pid=$!
trap 'kill "$pid" 2>/dev/null || true' EXIT
export LAB_URL="http://127.0.0.1:$port"
for i in {1..30}; do
  kill -0 "$pid" || { cat .local/forward.log; exit 1; }
  if grep -q "Forwarding from 127.0.0.1:" .local/forward.log && curl -fs "$LAB_URL/healthz" >/dev/null; then
    python3 scripts/smoke.py
    exit 0
  fi
  sleep 1
done
echo "Encaminhamento indisponível. Veja .local/forward.log." >&2
exit 1
