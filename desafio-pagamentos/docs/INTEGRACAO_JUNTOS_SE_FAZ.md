# Integração — Juntos Se Faz Gateway (staging)

Fonte: https://www.juntosefaz.com.br/gateway/docs (consultada em 03/12/2026).
A página é longa; se algo aqui parecer divergente, **confira na doc oficial** antes de codar.

## Links

- Página do gateway: https://www.juntosefaz.com.br/gateway
- Documentação: https://www.juntosefaz.com.br/gateway/docs
- Cadastro / conta (onde se pega o token de staging): https://www.juntosefaz.com.br/gateway/conta

## Básico

- **Base URL:** `https://www.juntosefaz.com.br/gateway/api/v1`
- **Auth:** `Authorization: Bearer <TOKEN>` + `Content-Type: application/json`
- **Rate limit:** 120 req/min por IP → HTTP 429
- **Body máximo:** 32 KB → HTTP 413

## ⚠️ Comportamento do sandbox (mais importante deste arquivo)

O staging é **totalmente simulado e stateless**:

- Operações **não são persistidas**. `GET /payments/:id` só **ecoa o id** recebido, devolvendo
  um objeto fake. Os IDs nem precisam existir.
- **Não há validação de transição de estado.** `POST /payments/:id/refund` devolve `refunded`
  mesmo para um pagamento que nunca foi aprovado.
- Todas as respostas vêm com `"simulated": true` e `"environment": "staging"`.
- Webhooks existem como recurso CRUD genérico (`/webhooks`), mas **não há documentação de
  entrega real de eventos, payload, assinatura ou secret**.
- Idempotência (`Idempotency-Key`) **não é documentada**.

**Consequência para o nosso projeto:**
1. **Nosso banco é a fonte da verdade.** Nunca confiar no `GET` do gateway para saber o estado.
2. **Nós validamos as transições** (máquina de estados no domínio) **antes** de chamar o gateway.
3. **Idempotência** de criação é responsabilidade nossa (header `Idempotency-Key`).
4. Webhook de entrada: implementar o nosso endpoint com validação **HMAC com secret próprio**
   e idempotência por `eventId`, deixando explícito no README que o sandbox não entrega
   eventos reais. Os testes e o Swagger simulam a chamada.

## Endpoints de pagamento

| Método | Path | Sucesso | Retorno |
|---|---|---|---|
| POST | `/payments` | 201 | cria (status inicial, ver abaixo) |
| GET | `/payments` | 200 | lista demo `{"simulated":true,"data":[...],"total":1}`; aceita `?reference=` |
| GET | `/payments/:id` | 200 | ecoa o id |
| PUT/PATCH | `/payments/:id` | 200 | update simulado, não persiste |
| DELETE | `/payments/:id` | 200 | `status: "deleted"` |
| POST | `/payments/:id/approve` | 200 | `status: "approved"` |
| POST | `/payments/:id/decline` | 200 | `status: "declined"` |
| POST | `/payments/:id/cancel` | 200 | `status: "cancelled"` |
| POST | `/payments/:id/capture` | 200 | `status: "captured"` |
| POST | `/payments/:id/refund` | 200 | `status: "refunded"` |
| POST | `/payments/:id/expire` | 200 | `status: "expired"` |
| POST | `/payments/:id/retry` | 200 | `status: "pending"` |
| POST | `/payments/:id/confirm` | 200 | `status: "confirmed"` |

Endpoints de ação aceitam body opcional `{"reason": "..."}`.
Outros recursos seguem o mesmo padrão: `/pix`, `/charges`, `/orders`, `/subscriptions`,
`/invoices`, `/refunds`, `/transfers`, `/cards`, `/webhooks`. **Vamos usar só `/payments`.**

### Criar pagamento

Request:
```json
{
  "amount": 39.9,
  "currency": "BRL",
  "reference": "teste-1",
  "method": "pix"
}
```

Response `201`:
```json
{
  "amount": 39.9,
  "currency": "BRL",
  "reference": "teste-1",
  "method": "pix",
  "id": "payments_0123456789abcdef",
  "type": "payments",
  "status": "pending",
  "environment": "staging",
  "simulated": true,
  "created_at": "2026-01-01T12:00:00.000Z",
  "pix_code": "SIMULATED_PIX_NOT_PAYABLE_payments_0123456789abcdef"
}
```

- `amount` em **reais, decimal** (não centavos). Converter de/para centavos no adapter.
- Campos aceitos (nenhum obrigatório; desconhecidos ignorados): `amount`, `currency`,
  `description`, `name`, `email`, `reference`, `customer_id`, `payment_id`, `order_id`,
  `method`, `quantity`, `interval`, `url`, `reason`, `metadata`, `status`.
- Só o POST de criação valida `amount` (número finito e positivo).
- **Método documentado: apenas `pix`.** Cartão e boleto não aparecem → nosso escopo é **Pix**.
- `reference` → mandar o **nosso id interno** (UUID), para rastrear dos dois lados.

### Simular cenários

No POST de criação, mandar `"status"` com `approved`, `declined` ou `failed` faz a resposta
vir com esse status. Qualquer outro valor → `pending`. Útil para testes manuais e para
demonstrar falha no Swagger.

## Erros do gateway

Formato: `{"error": "<code>"}`

| HTTP | `error` | Significado | Como tratamos |
|---|---|---|---|
| 400 | `request_error` | JSON inválido | bug nosso → log ERROR, 502 pro cliente |
| 401 | `invalid_token` | token ausente/inválido | config errada → log ERROR, 502 |
| 404 | `endpoint_not_found` | rota desconhecida | bug nosso → 502 |
| 413 | `request_error` | body > 32 KB | não deve ocorrer → 502 |
| 422 | `invalid_amount` | amount inválido | já validamos antes; se ocorrer → 502 |
| 429 | (varia) | rate limit | 503 + `Retry-After` |
| 500 | `request_error` | erro interno | 502, pagamento marcado `FAILED` com motivo |
| 503 | `sandbox_unavailable` | token do servidor não configurado | 503 |
| — | timeout / conexão | gateway fora | 504/502, pagamento marcado `FAILED` |

Regra geral: **erro do gateway nunca vaza cru para o cliente**. Vira um erro nosso
(`GATEWAY_ERROR`, `GATEWAY_UNAVAILABLE`, `GATEWAY_TIMEOUT`) com log estruturado contendo
status HTTP do gateway, código de erro, id do pagamento e latência. **Nunca logar o token.**

## Configuração (variáveis de ambiente)

```
JUNTOS_BASE_URL=https://www.juntosefaz.com.br/gateway/api/v1
JUNTOS_API_TOKEN=            # token de staging da conta; NUNCA commitar
JUNTOS_CONNECT_TIMEOUT_MS=2000
JUNTOS_READ_TIMEOUT_MS=5000
```
