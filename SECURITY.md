# Segurança

## Relato de vulnerabilidades

Não abra uma issue pública para vulnerabilidades. Use o canal privado de segurança do repositório e informe impacto, versão afetada, passos de reprodução e eventual mitigação. O prazo de resposta deverá ser formalizado antes de uma publicação pública.

## Práticas obrigatórias

- nenhum segredo ou credencial no Git;
- dependências atualizadas e verificadas automaticamente;
- menor privilégio em banco, infraestrutura e CI;
- senhas protegidas com algoritmo adaptativo;
- autenticação e autorização testadas em caminhos positivos e negativos;
- entrada validada no limite da aplicação;
- logs sem tokens, senhas ou conteúdo privado de mensagens;
- imagens e artefatos rastreáveis e imutáveis.

Use `.env.example` somente para nomes e valores locais não sensíveis. Credenciais comprometidas devem ser revogadas, não apenas removidas do histórico visível.
