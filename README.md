# User Registration Lab

**Curso prático em 3 partes · 161 aulas em commits individuais**

Cadastre uma conta, entre e acompanhe a entrega de uma mensagem de boas-vindas no perfil. O laboratório usa dois serviços Java 21 com Spring Boot, uma interface React com TypeScript e dois bancos PostgreSQL. O envio é simulado, sem e-mail real.

[Índice das aulas](docs/README.md) · [Experimentos](docs/experimentos.md) · [Progresso](PROGRESS.md) · [Versão da Parte 1](https://github.com/chmoreira12/user-registration-lab/tree/71ae2e570e5cbdf355642851db36af4eeaaf12ee)

## Início rápido no Ubuntu com Docker

Requer Git, Bash, OpenSSL e Docker Engine com Compose v2 compatível com `--wait`. Para o smoke, use Python 3. O build de Java e React acontece nas imagens. Na primeira execução, reserve tempo para baixar as dependências.

```bash
git clone https://github.com/chmoreira12/user-registration-lab.git
cd user-registration-lab
bash scripts/stack.sh up
```

Se já tem uma cópia, entre na raiz, pare os processos de desenvolvimento anteriores, atualize a main com `git pull --ff-only` e use `bash scripts/stack.sh up`. Preserve .env e .local. Os bancos do Compose são reaproveitados e o Flyway aplica a V3. Evite executar simultaneamente a pilha completa e o modo Vite.

Abra **[Registro no navegador](http://127.0.0.1:8088)**. Crie uma conta fictícia, entre e acompanhe o cartão de boas-vindas. Para confirmar as cinco operações automaticamente, execute `bash scripts/stack.sh smoke`.

| Objetivo | Comando na raiz |
| --- | --- |
| Ver os contêineres | `bash scripts/stack.sh ps` |
| Acompanhar as APIs | `bash scripts/stack.sh logs user-service notification-service` |
| Ativar Prometheus e Grafana | `bash scripts/stack.sh monitor` |
| Parar mantendo os dados | `bash scripts/stack.sh down` |

### Roteiros de estudo

- [Arquitetura e diagramas](docs/arquitetura.md)
- [Guia de monitoramento e testes de carga](docs/observabilidade.md)
- [Minikube, HPA, Ingress e rollback](docs/kubernetes.md)
- [Jenkins, SonarQube e Registry local](docs/jenkins.md)
- [Versão da Parte 2](https://github.com/chmoreira12/user-registration-lab/tree/5a5cefd70f3fa11b4bcecb2e5f825254c49b28be)

Esses módulos adicionais são opcionais. Para ler e executar o código na IDE, use o modo de desenvolvimento abaixo. As portas 5173, 8080 e 8081 e os dois Swagger desse modo ficam disponíveis diretamente no host.

## Modo de desenvolvimento no Ubuntu

Instale Git, JDK 21, Node.js 22.12+ ou 24 com npm, Docker com Compose v2 que aceite `--wait`, OpenSSL e curl. Confira `docker info` sem sudo. O Wrapper baixa o Maven. A primeira execução precisa de internet.

```bash
git clone https://github.com/chmoreira12/user-registration-lab.git
cd user-registration-lab
bash scripts/dev.sh
```

Se já clonou a Parte 1, entre na raiz do projeto com a branch main ativa, pare a API antiga e rode `git pull --ff-only` e `bash scripts/dev.sh`. Mantenha o .env e o volume do banco existentes. A migration V2 inclui as contas anteriores na fila de boas-vindas.

O script gera as chaves em .local, cria .env se necessário, sobe a infraestrutura, compila as APIs, instala os pacotes com npm ci e inicia o Vite. O Compose gerencia os bancos, o Redis e o Kafka. As aplicações rodam no host.

1. Abra [Registro](http://127.0.0.1:5173) e clique em **Criar conta**.
2. Informe dados fictícios e uma senha de no mínimo 8 caracteres e até 72 bytes em UTF-8.
3. Entre com a senha. O perfil consulta a notificação até aparecer **Processada**. A entrega pode terminar antes da primeira consulta.
4. Edite o nome. A saudação preserva o nome usado no cadastro. Sair e entrar novamente confirma a edição.
5. Encerre o terminal de desenvolvimento com Ctrl+C. Na raiz, execute `docker compose --profile tools down` para parar a infraestrutura preservando os volumes.

## O que acontece ao cadastrar

```mermaid
sequenceDiagram
    participant R as React
    participant U as User Service
    participant K as Kafka
    participant N as Notification Service
    R->>U: POST register
    U->>U: Salvar conta e outbox na mesma transação
    U-->>R: 201 Created
    U->>K: Publicar user.registered
    K->>N: Entregar evento
    N->>N: Registrar resultado uma única vez
    R->>U: POST login
    U-->>R: JWT
    R->>N: GET notifications/me
    N-->>R: Estado atual
```

A ordem entre login e consumo pode variar. O publicador consulta lotes a cada dois segundos, aguarda o ACK e marca a outbox. A entrega admite repetição. O consumidor usa restrições únicas e ON CONFLICT. Erros transitórios admitem duas novas tentativas. Eventos inválidos vão para user.registered.DLT. Quando falta o resultado, a API devolve PENDING. FAILED indica uma falha registrada para uma conta identificada.

| Componente | Endereço local | Operações |
| --- | --- | --- |
| React | [5173](http://127.0.0.1:5173) | Cadastro, login e perfil |
| User Service | [Swagger 8080](http://127.0.0.1:8080/swagger-ui/index.html) | POST /api/v1/auth/register e POST /api/v1/auth/login, GET e PATCH /api/v1/users/me |
| Notification Service | [Swagger 8081](http://127.0.0.1:8081/swagger-ui/index.html) | GET /api/v1/notifications/me |
| PostgreSQL | 5432 e 5433 | user_db e notification_db |
| Redis | 6379 | profiles::ID por até 5 minutos |
| Kafka | 9092 | user.registered e user.registered.DLT |
| Kafka UI | [8090](http://127.0.0.1:8090) | Opcional, use `docker compose --profile tools up -d kafka-ui` |

No Swagger, copie só o accessToken do login em **Authorize** em cada serviço. O JWT dura 15 minutos. O React mantém a sessão em memória e pede novo login após recarregar. O segundo serviço só lê a chave pública. Não publique .env ou .local.

## Testes

Em outro terminal na raiz, use Python 3 para criar uma conta de teste e verificar as cinco operações nas aplicações em execução.

```bash
python3 scripts/smoke.py
```

Para as suítes isoladas, deixe o Docker ativo. Não é preciso iniciar o Compose. As verificações Maven usam Testcontainers e o frontend usa Vitest. O script dev pula os testes para agilizar a inicialização.

```bash
(cd user-service && ./mvnw clean verify)
(cd notification-service && ../user-service/mvnw -f pom.xml clean verify)
(cd frontend && npm ci && npm test && npm run build)
```

O relatório JaCoCo do User Service fica em user-service/target/site/jacoco/index.html. Para testar sem Docker, defina PG_TEST_URL, PG_TEST_USER e PG_TEST_PASSWORD por serviço com bancos PostgreSQL **descartáveis e distintos**. Use REDIS_TEST_PORT no primeiro e KAFKA_TEST_BOOTSTRAP no segundo. As suítes gravam dados e consomem eventos.

## Executar pelo IntelliJ ou por partes

Na raiz, crie .env com base em .env.example se ainda não existir, defina a senha, rode `bash scripts/keys.sh` e `docker compose up -d --wait`. Importe cada pom e configure o diretório de trabalho de cada aplicação para a pasta que contém seu pom. Pelo terminal, rode cada linha em uma aba separada a partir da raiz.

```bash
(cd user-service && ./mvnw spring-boot:run)
(cd notification-service && ../user-service/mvnw -f pom.xml spring-boot:run)
(cd frontend && npm ci && npm run dev)
```

Com infraestrutura já disponível, `bash scripts/dev.sh --external` pula o Compose. Use os nomes de banco e usuários definidos em compose.yaml. O script espera as portas HTTP padrão.

## Se algo falhar

- Se o build reportar `Premature end of Content-Length delimited message body`, o download do Maven foi interrompido. Os Dockerfiles usam um cache persistente do BuildKit e fazem até três tentativas de empacotamento; a primeira execução ainda pode demorar. Em caso de falha, rode `bash scripts/stack.sh up` novamente. Evite limpar o cache, os volumes ou usar `--no-cache` para esse erro. Para obter a saída completa do build, use `BUILDKIT_PROGRESS=plain bash scripts/stack.sh up`.

- Consulte `docker compose ps`, `docker compose logs kafka` e `tail -f .local/*.log`.
- Se o PostgreSQL recusar a senha, confira o .env que criou o volume. Alterar a variável depois não redefine a senha armazenada.
- Em caso de porta ocupada, confira os processos ativos. DB_PORT, NOTIFICATION_DB_PORT e REDIS_PORT no .env configuram as portas publicadas.
- Se o perfil abrir sem mensagem, verifique a porta 8081 e o [roteiro de diagnóstico](docs/experimentos.md). A notificação é independente do login.

## Estudar por commits

| Aulas | Trilha |
| --- | --- |
| 001–048 | [API, autenticação, JPA e testes](docs/aulas/001.md) |
| 049–056 | [Redis e chaves locais](docs/aulas/049.md) |
| 057–065 | [Notification Service](docs/aulas/057.md) |
| 066–083 | [Kafka, outbox, idempotência e testes](docs/aulas/066.md) |
| 084–091 | [React e autenticação](docs/aulas/084.md) |
| 092 | [Diagnóstico da DLT](docs/aulas/092.md) |
| 093–099 | [Perfil, acompanhamento e Vitest](docs/aulas/093.md) |
| 100–105 | [Execução e experimentos](docs/aulas/100.md) |
| 106–112 | [Actuator, Micrometer e rastreamento](docs/aulas/106.md) |
| 113–122 | [Dockerfiles, Nginx e Compose](docs/aulas/113.md) |
| 123–128 | [Prometheus, Grafana, k6 e diagnóstico do proxy](docs/aulas/123.md) |
| 129–144 | [Kubernetes e entrega no Minikube](docs/aulas/129.md) |
| 145–153 | [Jenkins, SonarQube e Registry](docs/aulas/145.md) |
| 154–160 | [Verificação, concorrência e roteiros finais](docs/aulas/154.md) |
| 161 | [Cache e recuperação do build](docs/aulas/161.md) |

Liste as aulas com `git log --reverse --oneline --grep='^Aula '` e use `git show HASH` para examinar uma alteração. A aula 083 expõe uma falha reproduzível e a 092 a corrige.
