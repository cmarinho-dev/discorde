# ADR 0001: monólito modular no backend

- Status: aceito
- Data: 2026-08-19

## Contexto

O produto está no início, tem um único time e domínios ainda em descoberta. Serviços independentes adicionariam coordenação, implantação distribuída e consistência eventual antes de existir demanda comprovada.

## Decisão

Construir um único artefato Spring Boot, dividido em módulos por funcionalidade e com limites internos explícitos. PostgreSQL é o armazenamento transacional; Redis apoia presença e cache efêmero.

## Consequências

- desenvolvimento, testes e operação iniciais mais simples;
- transações locais preservam consistência nas operações centrais;
- módulos precisam de revisão para evitar acoplamento por conveniência;
- um módulo poderá ser extraído se escala, autonomia de equipe ou isolamento justificarem o custo.
