# Registro de uso de IA

Base para a seção "Uso de Inteligência Artificial" do README (exigida pelo desafio).
Adicionar uma linha ao fim de cada etapa.

## Ferramentas

- **Claude (chat)** — leitura do enunciado, pesquisa da documentação do gateway, escolha
  da integração e geração destes arquivos de contexto/planejamento.
- **Claude Code** — apoio na implementação, testes e documentação, dentro do repositório.

## Log

| Data | Etapa | O que a IA fez | Como validei |
|---|---|---|---|
| 03/12 | Planejamento | Resumiu o enunciado, comparou Juntos Se Faz × Pagsmile, levantou a doc do sandbox e propôs arquitetura, estados e plano | Li a doc oficial do gateway e testei o `POST /payments` com curl |
| 03/12 | Setup / banco | Ajustou o `pom.xml` (Java 21, JPA, Flyway, springdoc, Testcontainers, WireMock; removeu Resilience4j), criou `docker-compose.yml` com Postgres, `application.properties`, migrations V1/V2 e teste de contexto com Testcontainers | Build Maven, `docker compose up`, `./mvnw test` aplicando as migrations num Postgres real |
| 03/12 | Domínio + persistência | Gerou o agregado `Payment`, a máquina de estados em `PaymentStatus`, conversão reais↔centavos, entidades JPA, repositórios, mapper e adapter (porta `PaymentRepositoryPort`) | Testes da matriz completa de transições (64 pares), regras do `Payment` e teste do adapter com Testcontainers (round-trip, histórico, idempotency key, optimistic lock) |
| | | | |

## Como o código foi revisado e validado (preencher no fim)

- Revisão linha a linha de todo código gerado antes de cada commit
- Testes automatizados (unitários, WireMock, Testcontainers), incluindo cenários de erro
- Teste manual de ponta a ponta pelo Swagger UI contra o sandbox real
- Decisões de arquitetura discutidas e ajustadas por mim (ver `docs/ARQUITETURA.md`)
