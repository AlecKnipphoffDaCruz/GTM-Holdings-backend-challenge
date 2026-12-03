# Arquitetura e decisões

> Proposta inicial. Se mudarmos algo, atualizar este arquivo no mesmo commit.

## Domínio de negócio

**Loja de produtos digitais (Pix).** Um cliente cria um pagamento para um pedido
(`orderId` livre, string), recebe o código Pix, e o pagamento evolui de estado.
Mantém o escopo pequeno: o recurso central é **Payment**. Sem catálogo de produtos.

## Arquitetura: hexagonal "leve"

Mesma ideia que usei na KTO, sem cerimônia excessiva:

```
src/main/java/com/alec/payments/
├── domain/                  # regras puras, sem Spring
│   ├── Payment.java         # entidade de domínio + transições
│   ├── PaymentStatus.java   # enum + tabela de transições permitidas
│   ├── PaymentMethod.java   # PIX
│   └── exception/           # InvalidStatusTransitionException, PaymentNotFoundException...
├── application/
│   ├── port/in/             # casos de uso (interfaces) — CreatePaymentUseCase, etc.
│   ├── port/out/            # PaymentRepositoryPort, PaymentGatewayPort
│   └── service/             # PaymentService implementa os casos de uso
├── adapter/
│   ├── in/web/              # controllers, DTOs de request/response, ExceptionHandler, OpenAPI
│   ├── in/webhook/          # endpoint de webhook + validação HMAC
│   ├── out/persistence/     # JPA entities, Spring Data repos, mapper, adapter do port
│   └── out/gateway/         # client Juntos Se Faz (RestClient), DTOs do gateway, mapper de erros
└── config/                  # beans, properties tipadas (@ConfigurationProperties), segurança
```

Por que: o gateway é trocável (Juntos ↔ Pagsmile) só implementando `PaymentGatewayPort`,
e o domínio é testável sem Spring nem banco. Ótimo argumento para a entrevista.

## Máquina de estados (validada por NÓS, ver INTEGRACAO)

```
            ┌──────────► DECLINED
            │
CREATED ──► PENDING ──► APPROVED ──► REFUNDED
   │            │
   │            ├──────► CANCELLED
   │            └──────► EXPIRED
   └──► FAILED  (erro de integração na criação)
```

| Estado | Significado | Transições permitidas |
|---|---|---|
| `CREATED` | salvo localmente, gateway ainda não chamado | `PENDING`, `APPROVED`, `DECLINED`, `FAILED` |
| `PENDING` | aguardando pagamento do Pix | `APPROVED`, `DECLINED`, `CANCELLED`, `EXPIRED` |
| `APPROVED` | pago | `REFUNDED` |
| `DECLINED`, `FAILED`, `CANCELLED`, `EXPIRED`, `REFUNDED` | finais | nenhuma |

- Transição inválida → `InvalidStatusTransitionException` → **HTTP 409 Conflict**.
- A tabela de transições fica no enum `PaymentStatus` (`canTransitionTo`). Teste unitário
  cobrindo **toda** a matriz.
- Toda mudança de estado grava uma linha em `payment_status_history` (diferencial: histórico).

## Fluxo de criação (consistência)

1. Valida request (Bean Validation).
2. Se veio `Idempotency-Key` e já existe pagamento com essa chave → devolve o existente
   (**200**, mesmo body). Mesma chave com payload diferente → **422**.
3. Salva `Payment` com status `CREATED` (transação curta, commit).
4. Chama o gateway **fora da transação** (nunca segurar conexão de banco durante HTTP).
5. Sucesso → grava `gateway_id`, `pix_code`, status mapeado → **201** com `Location`.
6. Falha → status `FAILED` + `failure_reason`, log ERROR → **502/503/504** (ver INTEGRACAO).

Por que salvar antes: se a app cair entre a chamada e o update, fica um registro `CREATED`
rastreável em vez de um pagamento fantasma no gateway.

## Endpoints da nossa API (`/api/v1`)

| Método | Path | Descrição | Sucesso | Erros |
|---|---|---|---|---|
| POST | `/payments` | Cria pagamento Pix (header opcional `Idempotency-Key`) | 201 | 400, 401, 409, 422, 502, 503, 504 |
| GET | `/payments/{id}` | Consulta por id | 200 | 401, 404 |
| GET | `/payments` | Lista paginada com filtros `status`, `orderId`, `from`, `to`, `page`, `size` | 200 | 400, 401 |
| GET | `/payments/{id}/history` | Histórico de estados | 200 | 401, 404 |
| POST | `/payments/{id}/approve` | Simula confirmação do Pix (sandbox) | 200 | 401, 404, 409, 502 |
| POST | `/payments/{id}/cancel` | Cancela pagamento pendente | 200 | 401, 404, 409, 502 |
| POST | `/payments/{id}/refund` | Estorna pagamento aprovado | 200 | 401, 404, 409, 502 |
| POST | `/webhooks/juntos` | Recebe evento (HMAC + idempotência) | 200/202 | 400, 401 |

Ações (`approve`/`cancel`/`refund`): valida transição **localmente** → chama o endpoint de
ação do gateway → atualiza estado. Se o gateway falhar, o estado local **não muda**.

### Request de criação

```json
{
  "orderId": "order-123",
  "amount": 39.90,
  "description": "E-book Spring Boot",
  "customer": { "name": "Fulano", "email": "fulano@email.com" }
}
```

Validações: `orderId` obrigatório (1–64 chars); `amount` obrigatório, > 0, máx. 2 casas,
teto razoável (ex.: 100000.00); `email` válido; `description` ≤ 255.

### Response

```json
{
  "id": "5f0c...uuid",
  "orderId": "order-123",
  "amount": 39.90,
  "currency": "BRL",
  "method": "PIX",
  "status": "PENDING",
  "pixCode": "SIMULATED_PIX_NOT_PAYABLE_...",
  "gatewayId": "payments_0123456789abcdef",
  "createdAt": "2026-12-03T13:00:00Z",
  "updatedAt": "2026-12-03T13:00:00Z"
}
```

## Erros (formato único, RFC 7807 / `ProblemDetail` do Spring)

```json
{
  "type": "about:blank",
  "title": "Invalid status transition",
  "status": 409,
  "detail": "Cannot change payment from REFUNDED to CANCELLED",
  "instance": "/api/v1/payments/5f0c...",
  "code": "INVALID_STATUS_TRANSITION",
  "timestamp": "2026-12-03T13:00:00Z",
  "errors": [ { "field": "amount", "message": "must be greater than 0" } ]
}
```

Um `@RestControllerAdvice` central mapeia: validação → 400, JSON malformado → 400,
não encontrado → 404, transição → 409, idempotência conflitante → 422, gateway → 502/503/504,
qualquer outra → 500 sem stack trace no body.

## Modelo de dados (Flyway)

```sql
-- V1__create_payments.sql
CREATE TABLE payments (
  id               UUID PRIMARY KEY,
  order_id         VARCHAR(64)  NOT NULL,
  amount_cents     BIGINT       NOT NULL CHECK (amount_cents > 0),
  currency         CHAR(3)      NOT NULL DEFAULT 'BRL',
  method           VARCHAR(20)  NOT NULL,
  status           VARCHAR(20)  NOT NULL,
  description      VARCHAR(255),
  customer_name    VARCHAR(120),
  customer_email   VARCHAR(255),
  gateway_id       VARCHAR(100) UNIQUE,
  pix_code         TEXT,
  failure_reason   VARCHAR(255),
  idempotency_key  VARCHAR(100) UNIQUE,
  request_hash     VARCHAR(64),
  version          BIGINT       NOT NULL DEFAULT 0,   -- optimistic locking (@Version)
  created_at       TIMESTAMPTZ  NOT NULL,
  updated_at       TIMESTAMPTZ  NOT NULL
);
CREATE INDEX idx_payments_status     ON payments(status);
CREATE INDEX idx_payments_order_id   ON payments(order_id);
CREATE INDEX idx_payments_created_at ON payments(created_at);

-- V2__create_payment_status_history.sql
CREATE TABLE payment_status_history (
  id           BIGSERIAL PRIMARY KEY,
  payment_id   UUID        NOT NULL REFERENCES payments(id),
  from_status  VARCHAR(20),
  to_status    VARCHAR(20) NOT NULL,
  reason       VARCHAR(255),
  source       VARCHAR(20) NOT NULL,   -- API, GATEWAY, WEBHOOK
  created_at   TIMESTAMPTZ NOT NULL
);

-- V3__create_webhook_events.sql
CREATE TABLE webhook_events (
  event_id     VARCHAR(100) PRIMARY KEY,   -- PK garante idempotência
  payment_id   UUID,
  payload      JSONB       NOT NULL,
  received_at  TIMESTAMPTZ NOT NULL
);
```

Decisões: centavos em `BIGINT` (sem erro de ponto flutuante); `@Version` evita duas
requisições concorrentes atropelarem o estado; `UNIQUE` em `idempotency_key` e PK em
`event_id` garantem idempotência mesmo com corrida.

## Webhook (diferencial)

- `POST /api/v1/webhooks/juntos`, header `X-Signature: sha256=<hex>`.
- Assinatura = HMAC-SHA256 do **body cru** com `WEBHOOK_SECRET`, comparada com
  `MessageDigest.isEqual` (tempo constante). Inválida → 401.
- Payload esperado (definido por nós, documentado no Swagger):
  `{ "eventId": "...", "type": "payment.approved", "paymentId": "<gatewayId>", "occurredAt": "..." }`
- `eventId` já processado → 200 sem efeito. Transição inválida → registra e ignora (200),
  para o emissor não ficar reenviando.
- README deixa claro: o sandbox não entrega eventos; o endpoint está pronto e é testado
  com assinatura gerada nos testes.

## Segurança

- Autenticação simples por **API key** (`X-API-Key`, valor em `APP_API_KEY`), via filtro do
  Spring Security; Swagger e `/actuator/health` liberados. Opcional e só se der tempo.
  Swagger configurado com o esquema de segurança para dar pra testar pelo "Authorize".
- Segredos só por env; `application.properties` usa `${VAR}` sem default para segredos.
- Logs estruturados (JSON via `logstash-logback-encoder` ou o structured logging nativo do
  Spring Boot 3.4+), com `paymentId` no MDC. Nunca logar token, API key nem e-mail completo.
- Sem stack trace em respostas; `server.error.include-stacktrace=never`.

## Variáveis de ambiente (`.env.example`)

```
SERVER_PORT=8080
DB_URL=jdbc:postgresql://localhost:5432/payments
DB_USERNAME=payments
DB_PASSWORD=changeme
JUNTOS_BASE_URL=https://www.juntosefaz.com.br/gateway/api/v1
JUNTOS_API_TOKEN=
JUNTOS_CONNECT_TIMEOUT_MS=2000
JUNTOS_READ_TIMEOUT_MS=5000
WEBHOOK_SECRET=
APP_API_KEY=
```

## Estratégia de testes

| Camada | Ferramenta | O quê |
|---|---|---|
| Domínio | JUnit puro | matriz de transições, conversão centavos ↔ reais |
| Service | Mockito | fluxo de criação, idempotência, falha do gateway mantém estado coerente |
| Gateway adapter | WireMock | 201, 401, 422, 429, 500, timeout → exceções certas |
| Web | `@WebMvcTest` | validação 400, 404, 409, formato do ProblemDetail |
| Integração | `@SpringBootTest` + Testcontainers + WireMock | fluxo completo criar → aprovar → estornar |
| Webhook | `@WebMvcTest`/integração | assinatura válida/inválida, evento duplicado |
