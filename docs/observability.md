# Observabilidade

## Objetivo

A plataforma usa métricas para detectar degradação antes que ela se torne indisponibilidade. Prometheus coleta séries temporais do backend e Grafana apresenta dashboards. Logs e traces podem ser integrados posteriormente com Loki e Tempo sem alterar o contrato da aplicação.

```mermaid
flowchart LR
    API[Spring Boot Actuator] -->|/actuator/prometheus| Prometheus
    Prometheus --> Grafana
    Grafana --> Dashboard[Dashboard Discorde]
```

## Métricas mínimas

- tráfego, latência e erros HTTP;
- uso de CPU, memória, threads e garbage collector da JVM;
- utilização do pool de conexões do banco;
- mensagens publicadas por canal;
- heartbeats de presença recebidos;
- saúde dos componentes monitorados.

Métricas não devem carregar conteúdo de mensagens, e-mail, nome de usuário, token ou IDs de alta cardinalidade. O identificador do canal não é usado como tag para impedir crescimento não controlado das séries.

## Execução local

Na branch `backend`:

```bash
docker compose up -d
mvn spring-boot:run
```

Serviços:

| Serviço | Endereço | Uso |
| --- | --- | --- |
| API | `http://localhost:8080` | aplicação |
| Prometheus | `http://localhost:9090` | consultas e targets |
| Grafana | `http://localhost:3001` | dashboards (`admin` / `admin`) |

O datasource e o dashboard são provisionados automaticamente. As credenciais padrão existem somente para desenvolvimento local e devem ser substituídas em qualquer ambiente compartilhado.

## Segurança operacional

O endpoint `/actuator/prometheus` é acessível sem token da aplicação para permitir o scrape local. Em produção ele deve ficar em porta ou rede de gerenciamento, protegido por NetworkPolicy, firewall ou autenticação entre serviços; nunca deve ser exposto pelo ingresso público.

## Alertas iniciais recomendados

- API fora do ar por mais de 2 minutos;
- percentil 95 da latência HTTP acima do objetivo por 5 minutos;
- taxa de respostas 5xx acima de 2%;
- heap acima de 85% de forma sustentada;
- pool do banco próximo da saturação;
- ausência inesperada de mensagens ou heartbeats em períodos de tráfego conhecido.

Limiares definitivos devem ser derivados de SLOs e do comportamento observado, não copiados de forma arbitrária entre ambientes.
