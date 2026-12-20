# Kubernetes no Ubuntu

Use o perfil local **registration** do Minikube. Os comandos deste roteiro são para um laboratório descartável. O cluster possui bancos e chaves próprios. Os dados da Parte 2 no Compose continuam separados.

## Primeiro deploy

Instale Docker Engine, Minikube, kubectl, OpenSSL, curl, Python 3, Git e Bash. O script solicita quatro CPUs e 6 GiB para o nó. Se a máquina for limitada, pare a pilha Compose antes com `bash scripts/stack.sh down`. Guarde as chaves e senhas de .local/cluster para reutilizar os PVCs.

```bash
bash scripts/cluster.sh
bash scripts/secrets.sh
bash scripts/images.sh
bash scripts/deploy.sh
bash scripts/cluster-smoke.sh
kubectl --context registration -n registration port-forward service/frontend 8088:8080
```

Abra [Registro](http://127.0.0.1:8088). A última linha mantém o terminal ocupado até Ctrl+C. O teste anterior cria uma conta fictícia e usa a porta 18088. Se a porta estiver em uso, defina SMOKE_PORT.

O primeiro deploy pode levar alguns minutos. Imagens de terceiros precisam ser baixadas e os dois bancos precisam aplicar as migrations. Para evitar disputar o controle de outros clusters, use o contexto explícito inclusive nas consultas.

## Inspecionar a rede e os volumes

```bash
lab() { kubectl --context registration -n registration "$@"; }
lab get pods,services,pvc
lab get events --sort-by=.metadata.creationTimestamp
lab logs deployment/user-service --tail=30
lab logs deployment/notification-service --tail=30
```

Os bancos e o Kafka são StatefulSets com PVCs de 1 GiB por instância. A classe de armazenamento padrão do Minikube precisa estar ativa. Redis é descartável. O frontend faz proxy para dois Services internos. O usuário do navegador não precisa resolver esses nomes DNS.

### Ingress opcional

```bash
lab apply -f infra/k8s/ingress.yaml
lab get ingress
curl -H 'Host: registro.test' "http://$(minikube -p registration ip)/healthz"
```

O teste pressupõe rota do host ao IP do Minikube. Se o driver não oferecer essa rota, continue com o port-forward. O endpoint /healthz testa o Nginx, enquanto o smoke testa também as dependências.

### Escala manual e HPA

Antes de aplicar o HPA, aumente o número de consumidores e observe o rebalanceamento. Há três partições. Uma quarta réplica não aumentaria o paralelismo de consumo desse tópico.

```bash
lab scale deployment/notification-service --replicas=2
lab rollout status deployment/notification-service
lab get pods -l app=notification-service
bash scripts/cluster-smoke.sh
lab scale deployment/notification-service --replicas=1
lab apply -f infra/k8s/hpa.yaml
lab top pods
lab get hpa
```

A coleta de CPU pode levar alguns minutos. O alvo de 65% é relativo ao request de CPU. O HPA gerencia o consumidor. Não espere que leituras do perfil aumentem seu uso de CPU.

## Recuperação, atualização e rollback

1. Em outra aba, acompanhe `kubectl --context registration -n registration get pods -w`.
2. Execute `lab rollout restart deployment/notification-service`. Acompanhe com `lab rollout status deployment/notification-service`. Um novo Pod deve ficar pronto antes da saída do antigo.
3. Para experimentar uma entrega local, use uma tag de teste nova. Na primeira vez, rode os comandos abaixo. Troque a tag ao repetir.

```bash
bash scripts/images.sh aula156
bash scripts/deploy.sh aula156
lab rollout history deployment/frontend
bash scripts/cluster-smoke.sh
```

Para restaurar somente o frontend após confirmar que há uma revisão anterior, execute os comandos abaixo.

```bash
lab rollout undo deployment/frontend
lab rollout status deployment/frontend
bash scripts/cluster-smoke.sh
```

Para retornar as três imagens em conjunto, passe a tag anterior ao deploy.sh enquanto as imagens ainda estiverem no Docker local. Rollback de Deployment não desfaz migrations ou mudanças nos dados. Verifique a compatibilidade da versão anterior com o esquema antes da reversão.

## Parar sem destruir dados

```bash
minikube stop -p registration
```

Para retomar, use `minikube start -p registration` e repita o port-forward. Evite apagar .local/cluster ou o perfil se pretende manter as contas.
