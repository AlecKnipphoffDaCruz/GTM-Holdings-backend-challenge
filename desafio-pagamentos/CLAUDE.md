# CLAUDE.md — Desafio Back-end Júnior (API de Pagamentos)

Este arquivo é o ponto de entrada de contexto. Leia também a pasta `docs/`:

| Arquivo | Quando ler |
|---|---|
| `docs/DESAFIO.md` | Requisitos oficiais, critérios de avaliação e checklist de entrega |
| `docs/INTEGRACAO_JUNTOS_SE_FAZ.md` | Antes de mexer em qualquer coisa do client HTTP do gateway |
| `docs/ARQUITETURA.md` | Antes de criar classes/pacotes, endpoints, tabelas ou estados |
| `docs/PLANO.md` | Para saber em que etapa estamos e qual é o próximo commit |
| `docs/AI_USAGE.md` | Atualizar ao fim de cada etapa em que a IA ajudou (vai pro README) |

## Quem sou eu

- Alec Knipphoff da Cruz, estudante de Ciência da Computação (UNISC), dev back-end.
- Stack principal: **Java / Spring Boot, PostgreSQL, Docker**. Também conheço Kafka, Keycloak/OAuth2/JWT, AWS.
- Já trabalhei com **arquitetura hexagonal** em produção (KTO, time de cadastro/autenticação/KYC).
- GitHub: `AlecKnipphoffDaCruz`.

## O que é o projeto

Desafio técnico de processo seletivo para **Desenvolvedor Back-end Júnior**:
uma API HTTP que **cria e consulta transações de pagamento**, integrada ao gateway
**Juntos Se Faz (ambiente staging/sandbox)**, com persistência, controle de estados,
tratamento de erros, Swagger e README.

**Prazo: sexta, 04/12/2026, 23h59 (horário de Brasília).** O tempo é curto: priorize o
que está nos requisitos mínimos e só depois os diferenciais (ver `docs/PLANO.md`).

## Stack decidida

- Java 21 + Spring Boot 3.x (Web, Validation, Data JPA, Actuator)
- PostgreSQL 16 + Flyway (migrations versionadas)
- springdoc-openapi (Swagger UI em `/swagger-ui.html`)
- `RestClient` do Spring para chamar o gateway (com timeouts configurados)
- Testes: JUnit 5, Mockito, Spring Boot Test, Testcontainers (Postgres), WireMock (gateway)
- Docker + Docker Compose (app + postgres)
- Build: Maven

## Regras para você (Claude Code)

1. **Eu preciso entender e defender cada linha na entrevista.** Explique as decisões
   importantes em poucas frases quando gerar código. Prefira soluções simples e
   idiomáticas de Spring a abstrações espertas. Nada de over-engineering: é vaga júnior
   e o desafio diz que simples + funcional + seguro + documentado > complexo e incompleto.
2. **Commits pequenos e coerentes**, em **Conventional Commits** (`feat:`, `fix:`, `test:`,
   `docs:`, `chore:`, `refactor:`, `build:`). Ao terminar cada passo, sugira a mensagem
   do commit. O histórico de Git é avaliado — nunca juntar tudo num commit só.
3. **Nunca commitar segredos.** Token do gateway, senhas e secrets só via variável de
   ambiente. Manter `.env` no `.gitignore` e um `.env.example` sem valores reais.
4. **Toda mudança de endpoint atualiza o Swagger** (anotações `@Operation`,
   `@ApiResponse`, `@Schema` com exemplos de request/response e todos os status HTTP).
5. **Toda regra de negócio nova vem com teste**, incluindo cenários de erro.
6. **Mudança de schema = nova migration Flyway.** Nunca editar migration já aplicada.
7. Respostas de erro sempre no mesmo formato (ver `docs/ARQUITETURA.md` → Erros).
8. Dinheiro **nunca** em `double`: `BigDecimal` na API, `BIGINT` em centavos no banco.
9. Ao final de cada etapa, adicione uma linha em `docs/AI_USAGE.md` com o que foi feito
   com ajuda de IA e como foi validado.
10. Responda em português. Código, nomes de classes e mensagens de commit em inglês.

## Comandos (preencher conforme o projeto for criado)

```bash
docker compose up -d postgres     # sobe só o banco
./mvnw spring-boot:run            # roda a API local
./mvnw test                       # testes
docker compose up --build         # app + banco
```

Swagger UI: http://localhost:8080/swagger-ui.html
