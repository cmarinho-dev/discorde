# Produto e requisitos

## Objetivo

O Discorde permite que pessoas criem comunidades, organizem conversas em canais e troquem mensagens com baixa latência. O MVP deve ser simples de executar localmente e evoluir sem acoplamento desnecessário entre domínio, persistência e transporte.

## Personas

- Membro: entra em servidores, acompanha canais e envia mensagens.
- Administrador: cria servidores e canais e gerencia seus membros.
- Operação: acompanha saúde, erros e uso do serviço.

## Histórias do MVP

1. Como visitante, quero criar uma conta e iniciar uma sessão.
2. Como membro, quero ver os servidores dos quais participo.
3. Como membro, quero criar um servidor e me tornar seu proprietário.
4. Como proprietário, quero criar canais de texto.
5. Como membro, quero consultar e enviar mensagens em um canal.
6. Como membro, quero receber novas mensagens sem atualizar a página.
7. Como membro, quero identificar quem está disponível.

## Regras essenciais

- E-mail e nome de usuário são únicos sem considerar caixa.
- Senhas nunca são armazenadas em texto puro.
- Apenas membros podem ler ou escrever em um servidor.
- Apenas o proprietário pode criar canais no MVP.
- Mensagens vazias ou maiores que 2.000 caracteres são rejeitadas.
- Exclusões relevantes devem ser auditáveis; dados não desaparecem por efeitos colaterais implícitos.
- Paginação de mensagens usa cursor para permanecer estável durante novas publicações.

## Requisitos não funcionais

- Segurança: autenticação stateless, autorização no servidor e validação de toda entrada.
- Confiabilidade: migrações versionadas, operações idempotentes quando aplicável e tratamento uniforme de erros.
- Desempenho: histórico paginado e índices alinhados às consultas principais.
- Observabilidade: health checks, métricas, correlation ID e logs estruturados sem segredos.
- Acessibilidade: navegação por teclado, foco visível, HTML semântico e contraste adequado.
- Manutenibilidade: módulos coesos, testes por nível e dependências atualizáveis.

## Fora do MVP

- voz, vídeo e compartilhamento de tela;
- mensagens privadas e grupos;
- upload de arquivos;
- bots, webhooks e integrações externas;
- cargos, permissões granulares e moderação avançada;
- notificações push e aplicativos móveis.

Esses itens podem ser adicionados por decisões arquiteturais próprias, sem enfraquecer as regras de autorização do MVP.
