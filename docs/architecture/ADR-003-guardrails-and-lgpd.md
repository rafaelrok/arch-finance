# ADR 003 — Guardrails e memória da conversa

**Status** Aceito

O guardrail mascara CPFs, e-mails e alguns formatos de telefone e bloqueia categorias conhecidas de instruções que tentam alterar o comportamento do modelo. Ele roda antes do embedding e da chamada ao modelo. A saída passa por filtro de promessas financeiras, um reprompt no máximo, sanitização e disclaimer. A execução das tools depende de autorização e parâmetros tipados.

A memória é chaveada por titular e sessão. A inserção registra os turnos em uma operação atômica no Redis que aplica limite e TTL deslizante de 30 minutos. O Compose mantém Redis sem persistência em disco. A exclusão por sessão remove as mensagens disponíveis no momento da chamada. Os logs registram identificadores técnicos e eventos, sem conteúdo da conversa ou payload financeiro.

O filtro de PII é heurístico. Para uso com dados reais, além de autenticação de produção, a política de privacidade deve avaliar o contexto completo, a retenção do provedor, o ciclo de vida de consentimentos e os efeitos da remoção durante requisições em andamento. A validação no MCP acontece antes de cada leitura e pode concorrer com uma revogação posterior, em uma janela entre serviços.
