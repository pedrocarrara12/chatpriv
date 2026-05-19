# Corporate Chat

Sistema de chat corporativo inspirado no Spark Messenger, com Java 21, Spring Boot, Spring Security, LDAP/Active Directory, JWT, WebSocket/STOMP, PostgreSQL, Flyway, React TypeScript e Docker.

## Arquitetura

- Backend: Spring Boot 3, API REST protegida por JWT e WebSocket/STOMP.
- Autenticacao: LDAP/AD. Senhas nao sao armazenadas no banco.
- Banco: PostgreSQL com migrations Flyway.
- Frontend: React + TypeScript + Vite.
- Docker: `docker-compose.yml` com backend, frontend e PostgreSQL.

## Estrutura

```text
backend/src/main/java/com/companychat
  config
  controller
  dto
  entity
  exception
  repository
  security
  service
frontend/src
```

## Configuracao

Copie `.env.example` para `.env` e ajuste:

```bash
cp .env.example .env
```

Variaveis principais:

- `LDAP_URL`: URL do LDAP/AD.
- `LDAP_BASE_DN`: DN base do diretorio.
- `LDAP_MANAGER_DN` e `LDAP_MANAGER_PASSWORD`: conta de leitura para buscar atributos.
- `LDAP_USER_SEARCH_BASE`: base relativa de usuarios.
- `LDAP_USER_SEARCH_FILTER`: filtro de login, por exemplo `(sAMAccountName={0})` ou `(userPrincipalName={0})`.
- `JWT_SECRET`: segredo HMAC com pelo menos 32 caracteres.
- `CORS_ALLOWED_ORIGINS`: origem do frontend.

## Executar com Docker

```bash
docker compose up --build
```

Servicos:

- Frontend: http://localhost:5173
- Backend: http://localhost:8080
- PostgreSQL: localhost:5432

## Executar localmente

Backend:

```bash
cd backend
mvn spring-boot:run
```

Frontend:

```bash
cd frontend
npm install
npm run dev
```

## Fluxo de autenticacao

1. O frontend envia usuario e senha para `POST /api/auth/login`.
2. O backend autentica no LDAP/AD usando o filtro configurado.
3. O backend busca atributos do usuario no LDAP.
4. O perfil e sincronizado na tabela `users`, sem senha.
5. O backend retorna JWT.
6. APIs REST usam `Authorization: Bearer <token>`.
7. WebSocket/STOMP conecta em `/ws` com header `Authorization: Bearer <token>`.

## Endpoints REST

### `POST /api/auth/login`

Publico. Autentica via LDAP/AD.

Request:

```json
{
  "username": "joao.silva",
  "password": "senha-do-ad"
}
```

Response:

```json
{
  "token": "jwt",
  "tokenType": "Bearer",
  "expiresInSeconds": 28800,
  "user": {
    "id": "uuid",
    "username": "joao.silva",
    "displayName": "Joao Silva",
    "email": "joao@example.com",
    "department": "TI",
    "online": true
  }
}
```

### `GET /api/users/me`

Protegido. Retorna o usuario autenticado.

### `GET /api/users?q=texto`

Protegido. Lista contatos sincronizados no banco. Quando `q` e informado, o backend tambem consulta o LDAP/AD, sincroniza os perfis encontrados e retorna DTOs.

### `GET /api/conversations`

Protegido. Lista conversas do usuario autenticado.

### `GET /api/conversations/{conversationId}/messages?limit=100`

Protegido. Retorna historico de mensagens da conversa.

### `PATCH /api/conversations/read`

Protegido. Marca mensagens recebidas como lidas.

Request:

```json
{
  "conversationId": "uuid"
}
```

### `POST /api/messages`

Protegido. Envia uma mensagem via REST e tambem publica no canal WebSocket dos participantes.

Request:

```json
{
  "recipientId": "uuid",
  "content": "Ola"
}
```

Response: `MessageDto`.

## WebSocket/STOMP

Endpoint SockJS:

```text
/ws
```

Header de conexao:

```text
Authorization: Bearer <jwt>
```

Enviar mensagem:

```text
SEND /app/chat.send
```

Payload:

```json
{
  "recipientId": "uuid",
  "content": "Ola"
}
```

Receber mensagens:

```text
SUBSCRIBE /user/queue/messages
```

Marcar leitura:

```text
SEND /app/chat.read
```

Payload:

```json
{
  "conversationId": "uuid"
}
```

## Banco e Flyway

Migrations:

- `V1__create_chat_schema.sql`: usuarios, conversas, mensagens e indices.
- `V2__seed_optional_demo_users.sql`: reservado, sem dados por padrao.

## Observacoes de producao

- Use LDAPS (`ldaps://`) sempre que possivel.
- Troque `JWT_SECRET` antes de subir qualquer ambiente real.
- Para multiplas instancias backend, substitua o broker simples STOMP por RabbitMQ/ActiveMQ.
- Presenca online/offline em memoria/eventos WebSocket pode precisar de heartbeat e armazenamento distribuido em ambientes horizontais.
