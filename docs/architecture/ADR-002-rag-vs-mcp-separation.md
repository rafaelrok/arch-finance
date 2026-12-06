# ADR 002 — Recuperação normativa e ferramentas MCP

**Status** Aceito

O RAG responde sobre o conteúdo de documentos revisados. A ingestão substitui, em transação, os trechos de um espaço vetorial. A consulta restringe domínio, status ativo, data de vigência e espaço do embedding no banco. A API recupera as referências dos mesmos metadados usados na formação do contexto.

O cliente seleciona a ação em um campo tipado. O gateway MCP executa a ferramenta correspondente, passa o titular no contexto autenticado e o consentimento no argumento. O servidor verifica o titular, o escopo e a validade antes da consulta. Os valores das posições e simulações seguem diretamente para o cliente.

A chamada MCP usa HTTP sem estado e um cliente efêmero por operação. Isso mantém os headers de identidade dentro do escopo da chamada e tem o custo de inicialização por requisição. A busca vetorial é exata para a escala do corpus. O projeto usa o SDK MCP no servidor via Spring AI e LangChain4j no cliente.
