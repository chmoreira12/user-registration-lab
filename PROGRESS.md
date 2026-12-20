# Entrega das três partes

| Etapa | Aulas | Commits didáticos |
| --- | --- | --- |
| 1 · Backend, persistência, segurança e testes | 001–048 | 48 |
| 2 · Microsserviços, eventos, Redis e React | 049–105 | 57 |
| 3 · Contêineres, Kubernetes, CI/CD e observabilidade | 106–160 | 55 |

## Manutenção após a entrega

- Aula 161: o primeiro build na máquina do usuário encontrou uma transferência interrompida de Testcontainers. Ambos os Dockerfiles Java passaram a empacotar diretamente, com cache compartilhado de Maven e novas tentativas limitadas. O frontend também ganhou cache de npm. As suítes de testes continuam no fluxo de verificação/CI.

## Evidências da verificação final

- Java 21 com PostgreSQL 16 descartável, Redis e broker Kafka KRaft reais. Passaram 7 testes unitários e 13 de integração do User Service, 1 unitário e 3 de integração do Notification Service e 3 testes de React. O build de produção do Vite passou.
- O teste HTTP pelo Nginx confirmou cadastro, login, consulta, alteração e processamento da notificação. O teste com Chromium confirmou o fluxo da interface até a saída. O proxy rodou com endereços de loopback e diretório estático local em lugar dos caminhos da imagem.
- Prometheus coletou os dois serviços. As seis consultas do dashboard foram aceitas. promtool verificou a configuração e a regra de alerta.
- k6 com 3 usuários virtuais durante 30 segundos, 179 requisições HTTP contando preparação, nenhuma falha e p95 de 20,18 ms nas 177 leituras de perfil. O ensaio separado de concorrência retornou um 201 e um 409 para duas tentativas de criar a mesma conta. Os números descrevem apenas esta execução local.
- Compose verificou as configurações. Hadolint analisou os quatro Dockerfiles. Kustomize renderizou a pilha e kubeconform validou 18 recursos contra os esquemas do Kubernetes 1.33. O Jenkinsfile compilou como Groovy.

## Limites de verificação

O ambiente de desenvolvimento não tinha daemon Docker. Os testes de integração usaram instâncias de teste externas em vez do provisionamento automático pelo Testcontainers. Não foram executados os builds de imagens, a inicialização real pelo Compose, o cluster Minikube, a pipeline dentro do Jenkins, o envio ao Registry, o Quality Gate no SonarQube ou a interface do Grafana. Validação de arquivos e compilação Groovy não substituem esses testes operacionais.

[Execução](README.md) · [Índice](docs/README.md) · [Arquitetura](docs/arquitetura.md)
