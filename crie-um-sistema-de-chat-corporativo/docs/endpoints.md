# Documentacao dos Endpoints

Base URL local: `http://localhost:8080`

Todas as rotas, exceto login, exigem:

```text
Authorization: Bearer <jwt>
```

## Autenticacao

### `POST /api/auth/login`

Autentica no LDAP/AD e retorna JWT.

```json
{
  "username": "usuario",
  "password": "senha"
}
```

## Usuarios

### `GET /api/users/me`

Retorna o usuario autenticado.

### `GET /api/users?q=texto`

Lista contatos. Com `q`, pesquisa LDAP/AD e sincroniza os perfis encontrados.

## Conversas

### `GET /api/conversations`

Lista conversas do usuario autenticado.

### `GET /api/conversations/{conversationId}/messages?limit=100`

Retorna o historico da conversa.

### `PATCH /api/conversations/read`

Marca mensagens recebidas como lidas.

```json
{
  "conversationId": "uuid"
}
```

## Mensagens

### `POST /api/messages`

Envia mensagem via REST e publica nos canais WebSocket dos participantes.

```json
{
  "recipientId": "uuid",
  "content": "Mensagem"
}
```

## WebSocket/STOMP

Endpoint SockJS: `/ws`

Header STOMP CONNECT:

```text
Authorization: Bearer <jwt>
```

Enviar mensagem:

```text
SEND /app/chat.send
```

Receber mensagens:

```text
SUBSCRIBE /user/queue/messages
```

Marcar leitura:

```text
SEND /app/chat.read
```
