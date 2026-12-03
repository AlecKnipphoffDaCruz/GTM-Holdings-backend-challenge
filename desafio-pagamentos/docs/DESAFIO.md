# Desafio — Requisitos oficiais

Resumo fiel do enunciado do processo seletivo (Desenvolvedor Back-end Júnior).

## Objetivo

Avaliar desenvolvimento back-end: criação de APIs, persistência, integração com serviço
externo, organização de código e resolução de problemas. Ideia, finalidade e regras de
negócio são livres. Sem front-end. Linguagem/framework livres (sem preferência).

**Proposta:** API que permita **criar e consultar transações de pagamento** (loja virtual,
serviços, pedidos, produtos digitais etc.). Priorizar funcionalidade, consistência dos dados
e clareza dos contratos da API.

## Integração obrigatória

Uma das duas, em ambiente de testes:
- **Juntos Se Faz** ← **escolhida** (sandbox self-service, token liberado na hora)
- Pagsmile (descartada: docs técnicas e sandbox só via contato comercial + KYC; inviável no prazo)

## Requisitos mínimos (todos obrigatórios)

- [ ] API HTTP funcional, com endpoints de **criação e consulta** de pagamentos
- [ ] Integração funcional com a API de testes do Juntos Se Faz
- [ ] **Persistência** das transações em banco de dados
- [ ] **Controle dos estados** de pagamento e **tratamento de erros de integração**
- [ ] **Validação** dos dados recebidos e **códigos HTTP adequados**
- [ ] Código organizado em responsabilidades bem definidas
- [ ] Credenciais seguras, configuração por **variáveis de ambiente**
- [ ] **Swagger/OpenAPI** com todos os endpoints, parâmetros, schemas, exemplos de request
      e response e códigos de status HTTP
- [ ] **Swagger UI** funcionando e permitindo testar os endpoints

## Diferenciais (opcionais, contam positivamente)

- [ ] Autenticação e autorização
- [ ] Histórico de transações e filtros
- [ ] Webhooks com validação e idempotência
- [ ] Testes automatizados, inclusive cenários de erro
- [ ] Docker e Docker Compose
- [ ] Deploy em ambiente de testes
- [ ] Logs estruturados e boas práticas de segurança

## Critérios de avaliação

| Critério | Peso |
|---|---|
| Funcionalidade e contratos da API | 25% |
| Integração de pagamentos | 25% |
| Organização e qualidade do código | 15% |
| Segurança e validação de dados | 10% |
| Modelagem e persistência de dados | 10% |
| Git e histórico de commits | 5% |
| Documentação Swagger/OpenAPI (obrigatória) | 5% |
| README e facilidade de execução | 5% |

**Leitura:** 50% do peso está em contratos da API + integração. É onde investir primeiro.

## Uso de IA (obrigatório documentar no README)

Permitido e não penaliza. O README precisa ter:
- Ferramentas usadas e em quais etapas
- Funcionalidades/trechos feitos com IA e a finalidade
- Como o código foi revisado, validado e testado

O candidato precisa entender o código e explicar as decisões numa entrevista.
→ Registrar tudo em `docs/AI_USAGE.md` durante o desenvolvimento.

## Git

- Commits ao longo do desenvolvimento, pequenos e coerentes
- Conventional Commits (`feat: add payment endpoint`, `fix: validate payment amount`,
  `test: cover payment failures`, `docs: update setup instructions`)
- Nada de um único commit com o projeto inteiro
- `.gitignore` adequado; nenhuma senha, token ou credencial publicada

## README.md — conteúdo obrigatório

- [ ] Nome, descrição e objetivo do projeto
- [ ] Tecnologias e arquitetura adotada
- [ ] Instalação, execução local e configuração do banco
- [ ] `.env.example` + explicação de cada variável (sem segredos)
- [ ] Integração escolhida + explicação do fluxo de pagamentos
- [ ] URL do Swagger UI + como consultar/testar a API localmente
- [ ] Como rodar os testes
- [ ] Explicação do uso de IA
- [ ] Link da API hospedada (se houver)

## Entrega

- Repositório GitHub acessível à equipe (se privado, pedir o usuário deles)
- **Prazo: sexta, 04/12/2026, 23h59 (Brasília).** Extensão só pedindo por e-mail antes do prazo.
- Responder o e-mail com:

```
Assunto: Entrega do desafio Back-end Júnior — Alec Knipphoff da Cruz

Nome completo: Alec Knipphoff da Cruz
Link do repositório GitHub:
Integração de pagamento utilizada: Juntos Se Faz (staging)
Swagger UI (URL ou rota local): http://localhost:8080/swagger-ui.html
URL da API hospedada (opcional):
Observações (opcional):
```

## Considerações finais do enunciado

Não esperam algo complexo nem pronto para produção. **Simples, funcional, seguro e bem
documentado vale mais que complexo e incompleto.**
