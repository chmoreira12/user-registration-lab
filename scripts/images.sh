#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
tag=${1:-$(git rev-parse --short=12 HEAD)}
for service in user-service notification-service frontend; do
  docker build -t "registration-lab/$service:$tag" "$service"
done
