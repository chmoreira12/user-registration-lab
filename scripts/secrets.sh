#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
umask 077
mkdir -p .local/cluster
kubectl_lab() { kubectl --context registration -n registration "$@"; }
if [[ ! -s .local/cluster/private.pem ]]; then
  openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:2048 -out .local/cluster/private.pem
fi
openssl pkey -in .local/cluster/private.pem -pubout -out .local/cluster/public.pem
for db in users notifications; do
  if [[ ! -s .local/cluster/$db ]]; then
    openssl rand -hex 24 | tr -d '\n' > ".local/cluster/$db"
  fi
done

apply_secret() {
  kubectl_lab create secret generic "$@" --dry-run=client -o yaml | kubectl_lab apply -f -
}
apply_secret db-credentials --from-file=.local/cluster/users --from-file=.local/cluster/notifications
apply_secret jwt-public --from-file=.local/cluster/public.pem
apply_secret jwt-private --from-file=.local/cluster/private.pem
