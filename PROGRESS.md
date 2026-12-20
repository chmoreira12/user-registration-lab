# Progresso do laboratório

| Etapa | Aulas | Situação |
| --- | --- | --- |
| Parte 1 | 001–048 | API de usuários, Spring Security, JWT, JPA, Flyway, Swagger e testes |
| Parte 2 | 049–105 | Redis, notificações, Kafka, Transactional Outbox, React e execução local |
| Parte 3 | A partir da 106 | Planejada para Dockerfiles das aplicações, Kubernetes, Jenkins, observabilidade e carga |

## Verificações da Parte 2

- User Service com 7 testes unitários e 11 de integração aprovados.
- Notification Service com 1 teste unitário e 3 de integração aprovados, incluindo entrega de JSON inválido na DLT.
- React com 3 testes aprovados e build de produção concluído.
- Cadastro, login, notificação, edição e saída exercitados no Chromium. Teste HTTP repetido com Redis desligado.
- Script dev executado em modo --external com PostgreSQL 16, Redis 8 e Kafka 3.9.2 em KRaft. O Compose foi validado com config. O ambiente não disponibilizou o daemon Docker para iniciar as imagens declaradas ou executar o provisionamento automático do Testcontainers.

## Decisões e limites

O laboratório usa um broker e um publicador. A entrega admite reprocessamento. A notificação é um registro persistido com envio simulado. Uma invalidação perdida durante indisponibilidade do cache pode manter dados antigos até o TTL. O login no React é mantido em memória. A Parte 3 deverá substituir caminhos locais de chaves por montagens adequadas aos contêineres.

[Guia de execução](README.md) · [Aulas](docs/README.md) · [Experimentos](docs/experimentos.md)
