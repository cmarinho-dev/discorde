# Discorde Web

Interface web da plataforma Discorde, construída com Next.js, React e TypeScript.

## Executar localmente

Pré-requisitos: Node.js 22+ e a API da branch `backend` em execução.

```bash
cp .env.example .env.local
npm install
npm run dev
```

Abra `http://localhost:3000`. Para validar antes de enviar mudanças:

```bash
npm run typecheck
npm test
npm run build
```

A aplicação implementa cadastro/login, servidores, canais, membros, histórico e envio de mensagens, atualizações via STOMP/WebSocket, presença e layout responsivo.

---

## Visão geral do repositório

O repositório é organizado por branches para manter a documentação e as aplicações independentes:

| Branch | Conteúdo |
| --- | --- |
| `main` | Visão do produto, arquitetura, padrões e contratos |
| `backend` | API Java com Spring Boot |
| `frontend` | Aplicação web com Next.js |

## Escopo do MVP

- cadastro e autenticação de usuários;
- criação e participação em servidores;
- canais de texto dentro dos servidores;
- envio e histórico de mensagens;
- atualização em tempo real por WebSocket;
- indicação básica de presença;
- interface responsiva inspirada em aplicações modernas de chat.

Chamadas de voz e vídeo, bots, anexos e moderação avançada estão fora do primeiro incremento. O escopo completo e os critérios de aceite estão em [docs/product.md](docs/product.md).

## Stack

- Backend: Java 21, Spring Boot, Spring Security, Spring Data JPA, PostgreSQL, Redis, Flyway e WebSocket/STOMP.
- Frontend: Next.js, React, TypeScript, Tailwind CSS, TanStack Query e Zustand.
- Qualidade: Maven, ESLint, testes automatizados, Conventional Commits e CI.
- Operação: Docker Compose, Actuator, logs estruturados e configuração por ambiente.

## Começando

Cada aplicação possui instruções próprias na respectiva branch:

```bash
git switch backend   # API Spring Boot
git switch frontend  # aplicação Next.js
```

Antes de contribuir, leia [docs/development.md](docs/development.md) e [CONTRIBUTING.md](CONTRIBUTING.md).

## Documentação

- [Visão e requisitos](docs/product.md)
- [Arquitetura](docs/architecture.md)
- [Contrato HTTP e eventos](docs/api.md)
- [Desenvolvimento e entrega](docs/development.md)
- [Segurança](SECURITY.md)
- [Contribuição](CONTRIBUTING.md)

## Licença

Ainda não definida. Antes de distribuir ou reutilizar o código, adicione uma licença compatível com o objetivo do projeto.
