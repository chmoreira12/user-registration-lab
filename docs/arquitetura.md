# Arquitetura do laboratório

## Execução completa com Compose

```mermaid
flowchart TD
    B[Navegador] --> W[Nginx e React]
    W --> U[User Service]
    W --> N[Notification Service]
    U --> P[(PostgreSQL users e outbox)]
    U --> R[(Redis)]
    U --> K[Kafka]
    K --> N
    N --> D[(PostgreSQL notifications)]
    N --> F[Dead Letter Topic]
```

O React usa /api/v1 na mesma origem. O Nginx encaminha /api/v1/notifications/ para o consumidor e as outras rotas da API para o emissor. O Redis mantém apenas o DTO de leitura por até cinco minutos. Um PATCH invalida a entrada. Se a invalidação falhar, uma cópia antiga pode sobreviver até o vencimento.

## Caminho de um cadastro

1. AuthController valida a entrada e chama UserService.register.
2. O serviço normaliza o e-mail, calcula o hash BCrypt e grava usuário e outbox na mesma transação PostgreSQL. O commit permite o retorno HTTP 201.
3. OutboxRelay procura até vinte pendências por lote. RegistrationPublisher envia o JSON ao tópico user.registered. A chave Kafka é o ID do usuário.
4. Um ACK permite marcar published_at. Cair entre o envio e o UPDATE pode gerar duplicidade. A tabela de destino usa restrições únicas e uma operação idempotente.
5. O grupo welcome-notifications divide as três partições. O consumidor registra o resultado e simula o envio por log. Erros transitórios admitem duas repetições. O texto inválido segue para user.registered.DLT.
6. A consulta do usuário autenticado devolve PENDING enquanto não há resultado, PROCESSED quando o registro foi gravado e FAILED quando houve falha identificável. O React separa falta de conexão desses três estados.

A confirmação de publicação e a gravação da notificação ocorrem em serviços independentes. O cadastro não espera o envio. O sistema não garante execução única de um efeito externo. Um provedor real de e-mail precisaria de uma estratégia própria de idempotência.

## Login e identidade

```mermaid
sequenceDiagram
    participant B as Navegador
    participant U as User Service
    participant N as Notification Service
    B->>U: POST login
    U->>U: Validar credenciais e assinar JWT
    U-->>B: Token por 15 minutos
    B->>U: GET users/me com Bearer
    U-->>B: Perfil do subject
    B->>N: GET notifications/me com Bearer
    N->>N: Conferir assinatura e emissor
    N-->>B: Resultado do subject
```

O token fica em memória no React. O serviço de notificações recebe somente a chave pública. O ID do perfil vem do subject assinado. O valor X-Correlation-ID serve para pesquisa de logs e não participa da autorização.

## O que muda em cada modo

| Modo | Interface | APIs | Estado |
| --- | --- | --- | --- |
| Desenvolvimento | Vite em 5173 | JVMs no host, 8080 e 8081 | Compose |
| Compose completo | Nginx em 8088 | Rede interna do Compose | Mesmos volumes do modo de desenvolvimento |
| Minikube | Port-forward ou Ingress | Services no namespace registration | PVCs independentes |

O monitoramento pronto para uso acompanha a pilha Compose. O Minikube usa as sondas do Actuator e o Metrics Server. Jenkins, SonarQube e Registry formam uma pilha local independente.

## Limites

Os exemplos usam HTTP local, Kafka sem TLS e um único broker. O publicador foi dimensionado para uma instância. O polling consulta a cada 2,5 segundos e só termina ao receber um estado final, perder a conexão ou sair da tela. A outbox não tem limpeza automática. Use contas fictícias. O objetivo é estudar falhas e integração em ambiente local.
