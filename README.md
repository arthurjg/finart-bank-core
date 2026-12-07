# Core Banking – Spring Boot

API REST de backend com clientes, contas e movimentações, usando Spring Boot 3, JPA/Hibernate e H2 (em memória).

## Requisitos
- Java 17+
- Maven 3.9+

## Executar
```bash
mvn spring-boot:run
```
- Swagger UI: http://localhost:8080/swagger-ui.html
- Console H2: http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:corebanking`, user `sa`, senha vazia)

## Testes
```bash
mvn test
```

## Endpoints

| Método | Rota | Descrição |
|---|---|---|
| POST | `/api/customers` | Cadastra cliente |
| GET | `/api/customers?name=&page=&size=` | Busca clientes por nome (paginado) |
| GET | `/api/customers/{id}` | Consulta cliente |
| PUT | `/api/customers/{id}` | Atualiza nome/e-mail |
| GET | `/api/customers/{id}/accounts` | Contas do cliente |
| GET | `/api/customers/{id}/summary` | Qtde de contas ativas e saldo consolidado |
| POST | `/api/accounts` | Abre conta (`CHECKING`/`SAVINGS`) |
| GET | `/api/accounts/{id}` | Consulta conta |
| GET | `/api/accounts/{id}/balance` | Saldo |
| POST | `/api/accounts/{id}/deposits` | Depósito |
| POST | `/api/accounts/{id}/withdrawals` | Saque |
| POST | `/api/accounts/{id}/transfers` | Transferência para outra conta (pelo número) |
| GET | `/api/accounts/{id}/statement?from=&to=&type=` | Extrato paginado por período/tipo |
| PATCH | `/api/accounts/{id}/block` · `/unblock` · `/close` | Ciclo de vida da conta |

## Exemplo rápido
```bash
curl -X POST localhost:8080/api/customers -H 'Content-Type: application/json' \
  -d '{"name":"Maria Silva","cpf":"12345678901","email":"maria@email.com"}'

curl -X POST localhost:8080/api/accounts -H 'Content-Type: application/json' \
  -d '{"customerId":1,"type":"CHECKING"}'

curl -X POST localhost:8080/api/accounts/1/deposits -H 'Content-Type: application/json' \
  -d '{"amount":500.00,"description":"Depósito inicial"}'

curl "localhost:8080/api/accounts/1/statement?type=DEPOSIT"
```

## Decisões de projeto
- `BigDecimal` com escala 2 para valores monetários.
- Operações que alteram saldo usam lock pessimista (`SELECT ... FOR UPDATE`); transferências travam as contas em ordem de id para evitar deadlock. `@Version` serve como segunda proteção.
- Cada movimentação gera um registro imutável em `transactions` com o saldo após a operação.
- Erros de negócio → 422, não encontrado → 404, validação → 400, conflito → 409 (formato `ProblemDetail`).
- Para PostgreSQL/MySQL, troque o driver e o `datasource` no `application.yml`.
