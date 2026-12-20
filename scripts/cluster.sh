#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
minikube start -p registration --driver=docker --cpus=4 --memory=6144
minikube -p registration addons enable metrics-server
minikube -p registration addons enable ingress
kubectl --context registration apply -f infra/k8s/namespace.yaml
