# Desenvolvimento e entrega

## Fluxo Git

- `main` guarda documentação e decisões compartilhadas.
- `backend` parte de `main` e contém a API Spring.
- `frontend` parte de `main` e contém a aplicação Next.js.
- Trabalho novo deve usar branches curtas (`feature/...`, `fix/...`, `docs/...`) e pull requests.

Commits seguem Conventional Commits:

```text
feat(auth): add login endpoint
fix(messages): enforce channel membership
docs: record caching decision
test(server): cover server creation permissions
```

## Definition of Done

- critérios de aceite atendidos;
- lint, compilação e testes passam localmente e na CI;
- autorização e validação cobertas;
- migrações são retrocompatíveis ou têm plano explícito;
- logs não expõem senha, token ou dados pessoais;
- documentação e contrato atualizados;
- revisão concluída e rollback compreendido.

## Estratégia de testes

- Unitários: regras de domínio e funções puras, rápidos e isolados.
- Integração: repositórios, segurança, migrações e endpoints com infraestrutura real via containers.
- Contrato: compatibilidade entre API e clientes.
- Ponta a ponta: poucos fluxos críticos, como cadastro, criação de servidor e mensagem.

A pirâmide de testes favorece unidade e integração. Cobertura é um sinal, não uma meta isolada; regras críticas exigem testes explícitos.

## Ambientes

| Ambiente | Objetivo | Dados |
| --- | --- | --- |
| local | desenvolvimento rápido | descartáveis |
| test | CI e integração | isolados por execução |
| staging | validação próxima de produção | sintéticos |
| production | usuários reais | protegidos e auditados |

Configuração segue os princípios de aplicações de doze fatores. Nenhum segredo é versionado.

## CI/CD recomendado

1. validar formatação e lint;
2. compilar e executar testes;
3. analisar dependências e código;
4. criar artefato imutável;
5. aplicar migração e publicar em staging;
6. executar smoke tests;
7. promover o mesmo artefato para produção com aprovação.

## Versionamento

A API HTTP é versionada por caminho. Eventos carregam versão própria. Mudanças incompatíveis precisam de janela de migração e comunicação aos consumidores.
