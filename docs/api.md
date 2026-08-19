# Contrato da API

Prefixo HTTP: `/api/v1`. Conteúdo: `application/json`. Datas: ISO 8601 em UTC.

## Autenticação

| Método | Rota | Uso |
| --- | --- | --- |
| `POST` | `/auth/register` | Cria conta e retorna token |
| `POST` | `/auth/login` | Autentica e retorna token |
| `GET` | `/users/me` | Retorna o usuário autenticado |

O token de acesso é enviado em `Authorization: Bearer <token>`.

## Servidores e canais

| Método | Rota | Uso |
| --- | --- | --- |
| `GET` | `/servers` | Lista servidores do usuário |
| `POST` | `/servers` | Cria servidor |
| `GET` | `/servers/{serverId}` | Detalha servidor e canais |
| `POST` | `/servers/{serverId}/channels` | Cria canal de texto |
| `POST` | `/servers/{serverId}/members` | Adiciona membro por e-mail |
| `POST` | `/servers/{serverId}/presence/heartbeat` | Renova presença do usuário |

## Mensagens

| Método | Rota | Uso |
| --- | --- | --- |
| `GET` | `/channels/{channelId}/messages?before=&limit=` | Lista histórico |
| `POST` | `/channels/{channelId}/messages` | Publica mensagem |

O limite padrão é 50 e o máximo é 100.

## Formato de erro

```json
{
  "type": "https://discorde.dev/problems/validation",
  "title": "Dados inválidos",
  "status": 400,
  "detail": "A requisição contém campos inválidos.",
  "instance": "/api/v1/auth/register",
  "correlationId": "43ee73c0-19be-40d6-a830-e13e98f4de54",
  "errors": { "username": "deve ter entre 3 e 32 caracteres" }
}
```

Erros seguem RFC 9457. O consumidor deve se orientar por `status` e `type`, não por mensagens localizadas.

## Tempo real

- Endpoint STOMP: `/ws`
- Assinatura de mensagens: `/topic/channels/{channelId}`
- Publicação de presença: `/topic/servers/{serverId}/presence`

O frame STOMP `CONNECT` deve incluir `Authorization: Bearer <token>`. Assinaturas também validam a participação do usuário no servidor.

O MVP publica mensagens via HTTP e usa WebSocket para distribuição. O evento de mensagem é versionado:

```json
{
  "event": "message.created",
  "version": 1,
  "occurredAt": "2026-01-01T12:00:00Z",
  "data": {
    "id": "d3be11e5-4ca5-4707-8418-8ccf2751ceef",
    "channelId": "d69ed6fb-9488-4e07-a441-1b6c0b343aec",
    "content": "Olá!"
  }
}
```

O contrato detalhado deve evoluir para OpenAPI gerado e validado pela API.
