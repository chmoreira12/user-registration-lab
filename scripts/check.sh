#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
for file in scripts/*.sh; do bash -n "$file"; done
export DB_PASSWORD=validation-only
docker compose -f compose.yaml -f compose.apps.yaml -f compose.monitoring.yaml --profile '*' config -q
docker compose -f compose.ci.yaml --profile '*' config -q
kubectl kustomize infra/k8s >/dev/null
if command -v kubeconform >/dev/null; then
  manifest=$(mktemp --suffix=.yaml)
  trap 'rm -f "$manifest"' EXIT
  kubectl kustomize infra/k8s > "$manifest"
  kubeconform -strict -summary -kubernetes-version 1.33.0 "$manifest" infra/k8s/{namespace,ingress,hpa}.yaml
fi
if command -v promtool >/dev/null; then
  promtool check config infra/monitoring/prometheus.yml
fi
if command -v hadolint >/dev/null; then
  hadolint */Dockerfile infra/ci/Dockerfile
fi
