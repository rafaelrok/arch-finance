# ADR 001 — Arquitetura Hexagonal e propriedade de dados

**Status** Aceito

Os serviços têm domínio e casos de uso Java. As portas de entrada expõem os casos de uso, as portas de saída modelam as dependências e os adapters conversam com a infraestrutura. A composição Spring está em `config`. Os testes ArchUnit verificam as dependências de cada pacote usando Java 25.

Consentimento e investimentos têm bancos e usuários próprios em um PostgreSQL 17 local. Ingestão e consulta vetorial compartilham uma tabela como contrato interno, com papéis distintos para escrita e leitura. O kernel tem contratos de integração pequenos e infraestrutura compartilhada.

Benefícios incluem testes independentes de framework e autorização antes da leitura. As chamadas HTTP e MCP acrescentam latência e falhas parciais. Timeouts limitam a espera e falhas de autorização interrompem a consulta. Chave interna e identidades fixas são específicas ao laboratório.
