# Progresso

## Parte 1 concluída · Aulas 001 a 048

O User Service expõe cadastro, login, leitura e edição do próprio perfil. O contrato está no Swagger. O [guia de execução](README.md) e o [índice das aulas](docs/README.md) acompanham o código.

- Java 21, Spring Boot 3.5.16 e Maven Wrapper 3.9.11.
- PostgreSQL 16 com migration Flyway V1 e Hibernate em modo validate.
- Perfil local em loopback. JWT com ID no subject e chaves efêmeras para instância única.
- Verificação realizada com PostgreSQL 16.14 descartável via PG_TEST_URL, 6 testes unitários e 10 de integração aprovados. JaCoCo registrou 128 de 136 linhas cobertas.
- A API respondeu ao teste HTTP de cadastro, login, leitura, edição e releitura. O ambiente de validação não tinha Docker. A inicialização pelo Compose e pelo Testcontainers ficou sem execução.

## Parte 2 planejada · A partir da aula 049

Começar pelo Redis e pela invalidação do perfil após PATCH. Depois adicionar Notification Service, Kafka, tratamento de falhas e React. Antes de validar tokens em outro serviço, preparar distribuição da chave pública e persistência segura da chave privada.

## Parte 3 planejada

Conteinerizar aplicações, configurar Kubernetes e Jenkins e acrescentar observabilidade e experimentos de carga.
