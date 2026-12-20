#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
tag=${1:-$(git rev-parse --short=12 HEAD)}
[[ $tag =~ ^[A-Za-z0-9_][A-Za-z0-9_.-]{0,127}$ ]] || exit 2
lab() { kubectl --context registration -n registration "$@"; }
lab get secret db-credentials jwt-public jwt-private >/dev/null
for service in user-service notification-service frontend; do
  minikube -p registration image load "registration-lab/$service:$tag"
done

# As imagens são locais. Só o sufixo das três referências é substituído.
kubectl kustomize infra/k8s | sed "s|:local$|:$tag|" | lab apply -f -
for db in postgres notification-db kafka; do
  lab rollout status "statefulset/$db" --timeout=300s
done
for service in redis user-service notification-service frontend; do
  lab rollout status "deployment/$service" --timeout=300s
done
lab get pods
