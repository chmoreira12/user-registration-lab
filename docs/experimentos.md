# Experimentos locais

Faça os testes com contas fictícias. Mantenha o script de desenvolvimento aberto. Use outro terminal na raiz do repositório. Os comandos abaixo consideram as portas padrão.

## 1. Observar a expiração e a invalidação

Entre e identifique o número da conta no perfil. Substitua 1 pelo seu ID.

```bash
docker compose exec redis redis-cli GET profiles::1
docker compose exec redis redis-cli TTL profiles::1
```

O JSON contém o nome e o e-mail. O TTL deve estar entre 0 e 300. Edite o nome e consulte a chave novamente antes de sair. A API removeu a entrada, então o TTL deve ser -2. O próximo login seguido da leitura do perfil cria outra cópia.

## 2. Desligar o Redis

```bash
docker compose stop redis
python3 scripts/smoke.py
docker compose start redis
```

Confira os avisos em .local/user.log. O teste ainda deve terminar com sucesso. Se uma chave sobreviver a uma interrupção durante uma edição, a versão antiga poderá permanecer até o TTL expirar.

## 3. Cadastrar com o broker parado

1. Execute `docker compose stop kafka` depois que as APIs estiverem prontas.
2. Crie outra conta no navegador e entre. O cartão deve mostrar **Pendente**.
3. Rode a consulta abaixo. O horário de publicação da conta nova ficará vazio.

```bash
docker compose exec postgres psql -U lab -d user_db -c \
  "SELECT user_id, created_at, published_at FROM registration_outbox ORDER BY created_at DESC LIMIT 5"
```

4. Execute `docker compose start kafka` e aguarde o broker e o grupo se reconectarem. A tela consulta o resultado a cada 2,5 segundos.
5. Repita o SELECT e consulte a base de destino.

```bash
docker compose exec notification-db psql -U notifier -d notification_db -c \
  "SELECT user_id, status, created_at FROM notifications ORDER BY created_at DESC LIMIT 5"
```

A confirmação do produtor preenche published_at. A gravação no segundo banco é independente e pode ocorrer antes ou depois desse UPDATE. O envio é simulado por log.

## 4. Conferir a DLT e a repetição

Abra a [aula 083](aulas/083.md) e a [correção da aula 092](aulas/092.md). O teste publica texto inválido em um broker de teste e exige o mesmo conteúdo em user.registered.DLT. A suíte também simula uma falha anterior e reentrega após sucesso. Não é preciso inserir mensagens manualmente no ambiente de desenvolvimento.

```bash
cd notification-service
../user-service/mvnw -f pom.xml verify
```

Para explorar os tópicos locais em modo de leitura, execute na raiz `docker compose --profile tools up -d kafka-ui`. Abra [Kafka UI](http://127.0.0.1:8090). O broker da suíte é descartável e separado do broker local.
