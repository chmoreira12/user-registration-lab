#!/usr/bin/env bash
set -euo pipefail
tag=${1:?Informe a tag testada}
for service in user-service notification-service frontend; do
  image="registration-lab/$service:$tag"
  docker tag "$image" "127.0.0.1:5000/$image"
  docker push "127.0.0.1:5000/$image"
done
