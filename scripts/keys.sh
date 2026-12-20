#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
umask 077
mkdir -p .local
if [[ ! -s .local/private.pem ]]; then
  if [[ -e .local/public.pem ]]; then
    echo "Chave privada ausente. Confira o par em .local antes de gerar outro." >&2
    exit 1
  fi
  openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:2048 -out .local/private.pem
fi
openssl pkey -in .local/private.pem -pubout -out .local/public.pem
