# Arquitetura

## Visão geral

O sistema começa como um monólito modular. Essa escolha reduz custo operacional e mantém limites de domínio explícitos, permitindo separar serviços no futuro somente quando métricas e necessidades reais justificarem.

```mermaid
flowchart LR
    Browser[Next.js] -->|HTTPS / JSON| API[Spring Boot API]
    Browser <-->|WebSocket / STOMP| API
    API --> DB[(PostgreSQL)]
    API --> Cache[(Redis)]
    Prometheus -->|scrape| API
    Grafana --> Prometheus
```

## Backend

Os módulos são organizados por funcionalidade (`auth`, `user`, `server`, `channel`, `message`) e não apenas por tipo técnico. Dentro de cada módulo, responsabilidades de API, aplicação, domínio e infraestrutura permanecem separadas quando a complexidade exigir.

Princípios:

- regras do domínio não dependem de controllers;
- controllers validam e traduzem HTTP, mas não concentram regras;
- DTOs externos não expõem entidades JPA;
- transações são delimitadas nos serviços de aplicação;
- acesso a dados é feito por interfaces de repositório;
- Flyway é a fonte de verdade do esquema;
- WebSocket distribui eventos, enquanto HTTP continua responsável por comandos e histórico.

## Frontend

O App Router organiza rotas e layouts. Componentes de apresentação ficam separados de acesso remoto e estado de sessão.

- Server Components por padrão para conteúdo que não exige interação.
- Client Components somente nos limites interativos.
- TanStack Query para estado remoto e cache.
- Zustand apenas para estado efêmero da interface.
- validação de variáveis de ambiente no início da aplicação.
- adaptadores de API isolam o contrato HTTP da interface.

## Dados principais

```mermaid
erDiagram
    USER ||--o{ MEMBERSHIP : participates
    COMMUNITY_SERVER ||--o{ MEMBERSHIP : contains
    COMMUNITY_SERVER ||--o{ CHANNEL : organizes
    CHANNEL ||--o{ MESSAGE : contains
    USER ||--o{ MESSAGE : authors
```

Todas as entidades usam UUID, timestamps em UTC e integridade referencial no banco. Consultas de mensagens são ordenadas por criação e identificador para paginação determinística.

## Decisões e evolução

Mudanças estruturais relevantes devem receber um ADR em `docs/adr/`, contendo contexto, decisão, alternativas e consequências. A primeira decisão registrada formaliza o monólito modular.

## Segurança e confiança

- JWT de curta duração; refresh token rotacionável em cookie `HttpOnly` é a evolução recomendada.
- CORS restrito por ambiente.
- limites de requisição e proteção contra abuso antes da exposição pública.
- autorização repetida em cada operação sensível, inclusive conexões em tempo real.
- segredos apenas em variáveis de ambiente ou cofre de segredos.

## Observabilidade

Cada requisição recebe um identificador de correlação. Actuator expõe apenas endpoints operacionais necessários. Métricas mínimas: latência HTTP, taxa de erros, conexões WebSocket, mensagens publicadas e saturação do pool de banco.

Prometheus coleta as métricas do Actuator e Grafana apresenta os painéis operacionais. Configuração, métricas e alertas estão detalhados em [observability.md](observability.md).
