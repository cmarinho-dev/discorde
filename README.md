# Discorde API

Backend da plataforma Discorde, construído como monólito modular em Java 21 e Spring Boot.

## Executar localmente

Pré-requisitos: Java 21, Maven 3.9+ e Docker com Compose.

```bash
docker compose up -d
mvn spring-boot:run
```

A API estará em `http://localhost:8080`; o health check fica em `/actuator/health`. Copie `.env.example` apenas se precisar substituir os padrões locais.

## Verificação

```bash
mvn verify
```

Os endpoints estão descritos em [docs/api.md](docs/api.md). O primeiro fluxo recomendado é registrar um usuário, enviar o token Bearer, criar um servidor, criar ou selecionar um canal e publicar mensagens.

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
- [Observabilidade](docs/observability.md)
- [Segurança](SECURITY.md)
- [Contribuição](CONTRIBUTING.md)

## Licença

Ainda não definida. Antes de distribuir ou reutilizar o código, adicione uma licença compatível com o objetivo do projeto.
