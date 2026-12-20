# Observabilidade e carga

## Subir e inspecionar

```bash
bash scripts/stack.sh up
bash scripts/stack.sh monitor
bash scripts/stack.sh smoke
```

Abra [Prometheus Targets](http://127.0.0.1:9090/targets). Os dois destinos devem indicar UP. Em [Grafana](http://127.0.0.1:3000), use admin e a senha gerada em .local/grafana-password. Acesse **Dashboards → Registro · Operação**. O provisionamento é automático. O Grafana usa a senha inicial quando o volume é criado pela primeira vez.

| Pergunta | Consulta PromQL |
| --- | --- |
| As duas APIs respondem à coleta? | `up{job="registration"}` |
| Qual é a taxa de chamadas de negócio? | `sum by(application) (rate(http_server_requests_seconds_count{uri=~"/api/.*"}[1m]))` |
| Quanto heap cada serviço usa? | `sum by(application) (jvm_memory_used_bytes{area="heap"})` |
| Quantas conexões estão em uso? | `hikaricp_connections_active` |

Aguarde pelo menos duas coletas. A ausência de uma série de erros pode significar que ainda não houve respostas 5xx. O painel p95 usa buckets de histograma e uma janela de dois minutos. O k6 calcula o percentil a partir das amostras da execução.

## Seguir um cadastro pelos logs

Rode o smoke e use `bash scripts/stack.sh logs user-service notification-service`. Procure o registro HTTP POST com status 201. Copie o campo correlationId e busque o mesmo valor nos logs do publicador e na mensagem de envio simulado. Os eventos anteriores à V3 usam event_id como correlação. Login e consulta do perfil são outras requisições e podem ter IDs diferentes.

Os endpoints do Actuator não são publicados pelo Nginx. Para verificar a prontidão diretamente, rode `docker compose -f compose.yaml -f compose.apps.yaml exec user-service curl -fsS http://localhost:8080/actuator/health/readiness`.

## Exercitar concorrência e cache

Com k6 instalado no Ubuntu, rode os comandos a partir da raiz.

```bash
k6 run infra/load/concurrent.js
k6 run infra/load/profile.js
```

O primeiro script dispara dois cadastros simultâneos e exige um sucesso e um conflito. O segundo cria uma conta, faz login uma vez e consulta o mesmo perfil com três usuários virtuais por 30 segundos. A pausa é de meio segundo. A meta local é p95 abaixo de 500 ms, menos de 1% de falhas HTTP e mais de 99% de verificações corretas. Cada teste deixa uma conta fictícia.

Sem k6 instalado, no Docker Engine do Linux, use `docker run --rm -i --network host grafana/k6:1.0.0 run - < infra/load/profile.js`. O teste usa apenas a aplicação local em 127.0.0.1:8088.

## Observar uma interrupção

No ambiente Compose do laboratório, interrompa temporariamente apenas o serviço de notificações.

```bash
docker compose -f compose.yaml -f compose.apps.yaml stop notification-service
```

Observe a série up e a regra ApiUnavailable em [Alerts](http://127.0.0.1:9090/alerts). A regra precisa permanecer verdadeira por um minuto. O login continua disponível. Para restaurar o serviço, rode o comando abaixo, aguarde a recuperação e repita o smoke.

```bash
docker compose -f compose.yaml -f compose.apps.yaml start notification-service
bash scripts/stack.sh smoke
```

Encerre com `bash scripts/stack.sh down`. Os dados persistem em volumes. Os ensaios são locais e os tempos medidos dependem da máquina.
