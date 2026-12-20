# User Registration Lab

**Parte 1 de 3 · API de cadastro e autenticação**

Um laboratório para acompanhar o caminho de uma requisição do controller até o PostgreSQL. Cada commit numerado ensina uma mudança, com um exercício e os arquivos envolvidos.

[Índice das 48 aulas](docs/README.md) · [Progresso e próximas etapas](PROGRESS.md)

| Aulas | O que estudar |
| --- | --- |
| [001–004](docs/aulas/001.md) | Monorepo, Java 21, Maven e Spring Boot |
| [005–010](docs/aulas/005.md) | PostgreSQL 16, Flyway e Hibernate com Spring Data JPA |
| [011–022](docs/aulas/011.md) | DTOs, validação, transações, tratamento de erros e cadastro |
| [023–033](docs/aulas/023.md) | Spring Security, BCrypt, JWT, CORS e perfil |
| [034–037](docs/aulas/034.md) | Maven Wrapper, OpenAPI e Swagger UI |
| [038–048](docs/aulas/038.md) | Testes, cobertura e execução local |

## Rodar no Ubuntu

Use Git, **JDK 21** (confira com `javac -version`), Docker em execução e Docker Compose v2 com suporte a `--wait`. Os exemplos usam Bash. O Wrapper baixa o Maven no primeiro uso. Se já clonou o projeto, comece na raiz e pule os dois primeiros comandos.

```bash
git clone https://github.com/chmoreira12/user-registration-lab.git
cd user-registration-lab
# Crie a configuração uma única vez. O comando preserva um .env existente.
test -f .env || (umask 077 && printf 'DB_PASSWORD=%s\nDB_PORT=5432\n' "$(openssl rand -hex 24)" > .env)
docker compose up -d --wait
cd user-service
./mvnw spring-boot:run
```

Se preferir, copie `.env.example` para `.env` e substitua a senha por uma sequência local de letras e números antes de iniciar o banco. Execute o Maven dentro de `user-service` para que o perfil local encontre `../.env`. No IntelliJ, use esse diretório como working directory.

Quando aparecer `Started UserApplication`, abra [Swagger UI](http://127.0.0.1:8080/swagger-ui/index.html) ou [OpenAPI JSON](http://127.0.0.1:8080/v3/api-docs). Nesta etapa a interface de uso é o Swagger. O React entra na Parte 2.

## Fazer a primeira requisição

Use **Try it out** e **Execute** em cada operação. Os exemplos de cadastro e login já estão preenchidos no Swagger.

| Ordem | Método e caminho | O que observar |
| --- | --- | --- |
| 1 | `POST /api/v1/auth/register` | 201 com ID e data. Repetir o e-mail gera 409. |
| 2 | `POST /api/v1/auth/login` | 200 com accessToken. Copie só o valor do campo. |
| 3 | `GET /api/v1/users/me` | Clique em **Authorize**, cole o token sem o prefixo Bearer e consulte o perfil. |
| 4 | `PATCH /api/v1/users/me` | Envie `{"name":"Lia"}`. Repita o GET para ver o nome persistido. |

A senha tem no mínimo 8 caracteres e no máximo 72 bytes em UTF-8. O e-mail é salvo em minúsculas. O JWT dura 15 minutos. As chaves RSA são geradas em memória a cada inicialização. Faça login novamente se reiniciar a API. Os usuários continuam no volume do PostgreSQL.

Para repetir o fluxo automaticamente com a API ligada, abra outro terminal na raiz e execute `python3 scripts/smoke.py`. Cada execução cria uma conta de teste diferente no banco local.

## Testar e medir a cobertura

Em `user-service`, use um dos comandos abaixo.

```bash
./mvnw test          # 6 testes unitários, sem Docker
./mvnw clean verify  # inclui os 10 testes de integração e gera o relatório
```

O segundo comando usa Testcontainers para iniciar um PostgreSQL descartável pelo driver JDBC. Basta ter Docker funcionando. O banco do Compose pode estar desligado. Abra `target/site/jacoco/index.html` após o build.

Sem Docker, é possível usar um banco PostgreSQL 16 **descartável e exclusivo para testes**. Defina `PG_TEST_URL` com a URL JDBC e informe `PG_TEST_USER` e `PG_TEST_PASSWORD`. A suíte executa migrations e grava dados. Evite apontar para seu banco de desenvolvimento.

## Parar e diagnosticar

Encerre o processo Java com Ctrl+C. Na raiz, execute `docker compose down` para parar o banco mantendo o volume.

| Sintoma | Verificação |
| --- | --- |
| Porta 5432 ocupada | Altere DB_PORT no .env, por exemplo para 5433, e repita o comando de subida. |
| Porta 8080 ocupada | Use `SERVER_PORT=8085 ./mvnw spring-boot:run`. Ajuste a URL e passe a mesma variável ao script de teste. |
| Falha de conexão | Na raiz, confira `docker compose ps` e `docker compose logs postgres`. A senha do volume é definida na criação. Alterar o .env depois não muda a senha já gravada. |
| 401 no perfil | Refaça o login e substitua o token em Authorize. |
| Falha no Testcontainers | Verifique se `docker info` funciona com o seu usuário. |

## Estudar pelo Git

```bash
git log --reverse --oneline --grep='^Aula '
git show "$(git log -1 --format=%H --grep='^Aula 019 -')"
```

O segundo comando mostra somente a mudança da aula 019. Para executar uma aula antiga, use uma cópia de estudo com `git worktree add --detach ../lab-estudo HASH_DA_AULA`, substituindo o último argumento pelo hash escolhido. Crie um .env próprio e use outra porta para o banco se o projeto principal estiver ativo. As aulas iniciais mostram etapas intermediárias. O Wrapper chega na aula 034.
