# Plano de execução

Hoje: qui 03/12. **Prazo: sex 04/12, 23h59.** Cada item abaixo ≈ 1 commit.
Marcar `[x]` ao terminar. Se o tempo apertar, **parar na Fase 3** e ir direto à Fase 5.

## Fase 0 — Setup (qui manhã)

- [ ] Criar conta no Juntos Se Faz e pegar o token de staging; testar um `curl` no `POST /payments`
- [ ] `chore: initialize spring boot project` (Spring Initializr: Web, Validation, JPA,
      PostgreSQL, Flyway, Actuator, springdoc; Java 21; Maven)
- [ ] `chore: add gitignore and env example`
- [ ] `build: add docker compose with postgres`

## Fase 1 — Núcleo (qui tarde) → requisitos mínimos

- [ ] `feat: add payment domain model and status transitions` + teste da matriz
- [ ] `feat: add payments migrations` (V1, V2)
- [ ] `feat: add payment persistence adapter`
- [ ] `feat: add juntos se faz gateway client` (RestClient, timeouts, `@ConfigurationProperties`)
- [ ] `feat: map gateway errors to domain exceptions` + `test: cover gateway error responses` (WireMock)
- [ ] `feat: add create payment endpoint`
- [ ] `feat: add get payment by id endpoint`
- [ ] `feat: add global exception handler with problem details`
- [ ] `test: cover payment creation and validation errors`

## Fase 2 — Estados e consulta (qui noite)

- [ ] `feat: add approve, cancel and refund actions`
- [ ] `test: cover invalid status transitions`
- [ ] `feat: add payment listing with filters and pagination`
- [ ] `feat: add payment status history`

## Fase 3 — Swagger completo (sex manhã) → obrigatório

- [ ] `docs: document endpoints with openapi annotations` (exemplos de request/response,
      todos os códigos HTTP, schemas, parâmetros, esquema de auth)
- [ ] Testar **tudo** pelo Swagger UI de ponta a ponta

## Fase 4 — Diferenciais (sex tarde), por custo/benefício

1. [ ] `feat: add idempotency key support on payment creation` + teste
2. [ ] `build: dockerize application` (Dockerfile multi-stage + app no compose)
3. [ ] `test: add integration tests with testcontainers`
4. [ ] `feat: add api key authentication` + Swagger "Authorize"
5. [ ] `feat: add structured logging`
6. [ ] `feat: add webhook endpoint with hmac validation` + `test: cover webhook signature and duplicates`
7. [ ] Deploy (Render/Railway/Fly com Postgres gerenciado) — **só se sobrar tempo**

## Fase 5 — Entrega (sex noite, até ~22h, com folga)

- [ ] `docs: write readme` (ver checklist em `DESAFIO.md`) — incluir diagrama do fluxo
      e da máquina de estados, e a seção de IA a partir de `AI_USAGE.md`
- [ ] Clonar o repo numa pasta limpa e seguir o README do zero (`docker compose up`) — tem que funcionar
- [ ] `git log --oneline` revisado; `git grep -i token` / conferir que nenhum segredo vazou
- [ ] Repo público (ou acesso liberado)
- [ ] Responder o e-mail com o template de `DESAFIO.md`

## Riscos conhecidos

- **Sandbox fora do ar / token não liberado** → o WireMock garante que os testes passam
  mesmo assim; documentar no README.
- **Tempo** → diferenciais são em ordem de prioridade; webhook e deploy são os primeiros a cair.
- **Rate limit 120 req/min** → não rodar testes de integração contra o sandbox real; usar WireMock.
