# Pipeline local com Jenkins

O controlador fica no Docker. Um agente dedicado no Ubuntu executa builds e usa o Docker do host. O controlador não recebe acesso direto ao socket do Docker. Use apenas o código confiável do seu laboratório nesse agente, que terá acesso às ferramentas e recursos da máquina.

## 1. Preparar o agente e o controlador

O agente precisa de Bash, Git, JDK 21, Node.js 22.12+ ou 24, npm, Docker com Compose v2, kubectl, curl e Python 3. O deploy também requer Minikube. As verificações adicionais de kubeconform, promtool e hadolint são executadas se os programas existirem no PATH. Confirme que docker info funciona para o usuário do agente.

```bash
docker compose -f compose.ci.yaml up -d --build jenkins
docker compose -f compose.ci.yaml logs -f jenkins
```

Quando o controlador iniciar, encerre apenas a visualização de logs com Ctrl+C. No primeiro acesso, leia a senha local com o comando abaixo. Mantenha o valor privado.

```bash
docker compose -f compose.ci.yaml exec jenkins cat /var/jenkins_home/secrets/initialAdminPassword
```

Abra [Jenkins](http://127.0.0.1:8082), conclua a configuração inicial e crie o administrador. A imagem instala Pipeline, Git, Credentials Binding, JUnit e Stage View.

## 2. Conectar o agente

1. Em **Manage Jenkins → Nodes**, crie um agente permanente chamado **registro-local**, com um executor, rótulo **registro-local** e diretório de trabalho absoluto no Ubuntu, por exemplo /home/seu-usuario/jenkins-agent.
2. Escolha o método em que o agente inicia a conexão com o controlador. Salve e abra a página do nó.
3. Em outro terminal do Ubuntu, siga o comando gerado pelo Jenkins para baixar agent.jar e conectar por **WebSocket**. Use a URL http://127.0.0.1:8082/ e o argumento -webSocket. O segredo do agente não deve entrar no Git. Mantenha o processo aberto.
4. Confirme que o nó aparece online. Use a mesma conta do Ubuntu que iniciou o perfil registration do Minikube se habilitar DEPLOY.

## 3. Criar o job

Crie um item **Pipeline** e selecione **Pipeline script from SCM**. Use Git com a URL https://github.com/chmoreira12/user-registration-lab.git, branch `*/main` e caminho `Jenkinsfile`. Salve e execute a primeira vez. Os três parâmetros vêm desmarcados.

```mermaid
flowchart TD
  A[Checkout e validações] --> B[Verify das APIs]
  B --> C[Testes e build React]
  C --> D{SONAR}
  D -->|Sim| E[Quality Gate]
  D -->|Não| F[Imagens]
  E --> F
  F --> G{PUBLISH}
  G -->|Sim| H[Registry local]
  G -->|Não| I{DEPLOY}
  H --> I
  I -->|Sim| J[Minikube e smoke]
  I -->|Não| K[Concluir]
  J --> K
```

Abra o histórico da execução para consultar JUnit e os relatórios JaCoCo arquivados. Um erro de teste ou de build encerra a execução antes da publicação.

## 4. Ativar integrações independentes

| Parâmetro | Preparação | Resultado |
| --- | --- | --- |
| SONAR | Subir o SonarQube e cadastrar sonar-lab | O scanner aguarda a decisão de qualidade dos dois projetos Java |
| PUBLISH | Iniciar o Registry local | Registra as três imagens no host, porta 5000 |
| DEPLOY | Preparar o cluster e os Secrets | Carrega as imagens locais no Minikube, acompanha os rollouts e testa via HTTP |

### SonarQube

```bash
docker compose -f compose.ci.yaml --profile quality up -d sonarqube
```

Abra [SonarQube](http://127.0.0.1:9000), conclua o primeiro acesso local e crie um token com permissão para analisar registration-user-service e registration-notification-service. Se a criação automática de projetos estiver desabilitada, crie ambos antes. No Jenkins, salve o token em Credentials como **Secret text** com ID **sonar-lab**. O scanner recebe SONAR_TOKEN durante a etapa de qualidade.

Se o serviço não iniciar, confira `docker compose -f compose.ci.yaml logs sonarqube` para diagnosticar memória ou limites do host. A instalação é para estudo local, com banco embutido.

### Registry e entrega

```bash
docker compose -f compose.ci.yaml --profile registry up -d registry
```

Após publicar, confira `curl http://127.0.0.1:5000/v2/_catalog`. A pipeline só publica no endereço local. Para DEPLOY, execute uma vez os passos cluster.sh e secrets.sh do [guia de Kubernetes](kubernetes.md). A pipeline carrega imagens da máquina do agente diretamente e dispensa PUBLISH. O rollback fica sob controle do operador.

## 5. Encerrar

Pare o processo do agente e execute `docker compose -f compose.ci.yaml --profile '*' down`. Os volumes do controlador, da análise e do registro permanecem no host.
