# Arch Finance

Laboratório em Java 25 para combinar explicação normativa baseada em fontes públicas, consulta a carteiras sintéticas e simulação de portabilidade. O fluxo integra cinco microsserviços com Arquitetura Hexagonal, Spring Boot 4.2.0, Spring Cloud 2026.0.0 e LangChain4j 1.24.1. A revisão `beta34` acompanha os módulos LangChain4j ainda distribuídos como beta no BOM.

## Arquitetura

```mermaid
flowchart TB
    U["Cliente HTTP"] --> A["Advisor Orchestrator"]
    U --> C["Consent Service"]
    A -->|"Conhecimento · RAG"| V[("pgvector")]
    R["RAG Ingestion Service"] -->|"Seed aprovado"| V
    A -->|"Ação em tempo real · MCP"| M["MCP Server"]
    M -->|"Autoriza antes da leitura"| C
    M -->|"Somente após autorização"| I["Investments Service"]
    A -->|"Memória com TTL"| K[("Redis")]
    C --> D[("PostgreSQL · consentimentos")]
    I --> F[("PostgreSQL · posições")]
```

| Módulo | Responsabilidade |
|---|---|
| `openfinance-consent-service` | Registra, autoriza e revoga o consentimento sintético por titular, escopo e expiração |
| `openfinance-investments-service` | Consulta posições sintéticas e calcula a simulação de elegibilidade com `BigDecimal` |
| `openfinance-mcp-server` | Expõe `get_investment_portfolio` e `simulate_portability` via MCP Streamable HTTP. Valida o consentimento em cada chamada |
| `rag-ingestion-service` | Indexa o Markdown revisado em uma transação no PostgreSQL 17 com pgvector |
| `ai-advisor-orchestrator` | Aplica guardrails, recupera normas vigentes, consulta MCP para ações explícitas e mantém memória no Redis 7.4 |
| `shared-kernel` | Contratos pequenos de integração, contexto de observabilidade e infraestrutura compartilhada |

O cliente escolhe a operação no campo `operation`. O modelo recebe apenas a pergunta sanitizada, os turnos de memória e os trechos normativos. A API entrega o resultado financeiro em `operationData`, diretamente a partir da resposta MCP. Os campos `sources` são derivados dos metadados recuperados do banco.

## Executar

Pré-requisitos para o ambiente local: Docker Engine e Docker Compose v2. Para executar Maven no host, use JDK 25 e Maven 3.9+. Python 3.9+ executa o roteiro automatizado.

```sh
docker compose up -d --wait
mvn clean test
python scripts/e2e.py --traces
```

O Compose constrói os serviços na primeira execução e ingere automaticamente os dois documentos em [docs/knowledge-base](docs/knowledge-base). Depois de editar código, execute `docker compose up --build -d --wait`. A ingestão manual autenticada está disponível no roteiro HTTP. Para parar o ambiente, execute `docker compose down`.

| Endpoint local | URL |
|---|---|
| Advisor | [localhost:8080](http://localhost:8080/actuator/health/readiness) |
| Consentimento | [localhost:8081](http://localhost:8081/actuator/health/readiness) |
| MCP (JSON-RPC com autenticação interna) | [localhost:8083/mcp](http://localhost:8083/mcp) |
| Ingestão | [localhost:8084](http://localhost:8084/actuator/health/readiness) |
| Jaeger | [localhost:16686](http://localhost:16686) |

A coleção [e2e-orchestration.http](docs/http/e2e-orchestration.http) registra um consentimento e reaproveita o UUID nas operações seguintes. Ela usa o HTTP Client da JetBrains. O script Python funciona sem dependências adicionais e cobre o mesmo fluxo, com verificações de resultado e de status HTTP.

```sh
curl -fsS http://127.0.0.1:8081/consents \
  -H 'Authorization: Bearer demo-alice' -H 'Content-Type: application/json' \
  -d '{"validMinutes":30,"scopes":["INVESTMENTS_READ","PORTABILITY_SIMULATE"]}'

curl -fsS http://127.0.0.1:8080/advisor/query \
  -H 'Authorization: Bearer demo-alice' -H 'Content-Type: application/json' \
  -d '{"sessionId":"f6c0847f-caa7-4ea6-8cc8-7234a83a2eb4","operation":"KNOWLEDGE","question":"Como funciona o consentimento no Open Finance?"}'
```

Para consultar carteira, use `PORTFOLIO` e informe o `consentId` da primeira chamada. Para simular, use `SIMULATE_PORTABILITY` com um destino `DEMO_A` ou `DEMO_B`. O consentimento de outra identidade, vencido, revogado, inexistente ou sem escopo resulta em HTTP 403. O bloqueio de entrada retorna HTTP 422. A memória expira após 30 minutos sem uma resposta armazenada e pode ser removida com `DELETE /advisor/sessions/{sessionId}`.

## Perfis de IA

| Perfil | Como executar | Embedding padrão |
|---|---|---|
| `demo` | `docker compose up -d --wait`. Extração determinística de trechos e embedding por hash local | 256 dimensões |
| `openai` | Configure `AI_PROFILE=openai` e `OPENAI_API_KEY` no ambiente ou em `.env` | `text-embedding-3-small`, 1536 dimensões |
| `ollama` | Configure `AI_PROFILE=ollama` e `OLLAMA_BASE_URL` acessível aos contêineres. Baixe os modelos `qwen2.5:7b` e `nomic-embed-text` na instância Ollama | `nomic-embed-text`, 768 dimensões |

A identidade do espaço vetorial combina provedor, modelo e dimensão. O perfil se aplica ao Advisor e ao Ingestion, que reindexa o corpus ao iniciar. Configure os dois serviços com o mesmo espaço. Os nomes e dimensões podem ser ajustados pelas variáveis de ambiente declaradas em [docker-compose.yml](docker-compose.yml). Os perfis externos são opcionais, consomem seus próprios recursos e ficam fora do CI.

## Testes e telemetria

- `mvn clean test` roda JUnit 5, ArchUnit em cada serviço e Testcontainers com pgvector e Redis. O teste integrado injeta um modelo determinístico para validar reprompt, máscara de CPF, fontes vigentes e expiração da memória.
- `mvn clean test -DskipInfraTests=true` roda a parte sem Docker. O teste de infraestrutura fica registrado como ignorado e é obrigatório no CI.
- O GitHub Actions roda também a composição dos cinco serviços e o teste de fumaça HTTP/MCP. A opção `--traces` verifica um trace compartilhado por Advisor, MCP, Consent e Investments.
- Logs JSON correlacionam `traceId` e `consentId`. O identificador de consentimento é propagado nas chamadas autorizadas e fica acessível por `ScopedValue` no escopo de cada serviço. O trace cruza adapters HTTP via W3C Trace Context e segue por OTLP ao Jaeger.

## Limites do laboratório

Os serviços de consentimento e investimentos usam identidades e posições sintéticas. O ambiente usa credenciais descartáveis e portas públicas limitadas a loopback. A integração com participantes reais requer autenticação de usuários e serviços, autorização alinhada à jornada oficial, avaliação de privacidade, monitoramento de abuso e revisão do corpus. Guardrails por padrões reduzem casos conhecidos de manipulação e exposição de PII. O caminho de autorização funciona de forma independente das heurísticas do modelo. As decisões e os limites estão nos [ADRs](docs/architecture).

Licença [MIT](LICENSE).
