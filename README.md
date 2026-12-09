# Finart Bank Core API 

microserviço/API de core banking com gestão de clientes e contas

![Java](https://img.shields.io/badge/Java-25-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2.0-brightgreen)
![Maven](https://img.shields.io/badge/Maven-3.10.2-blue)
![Docker](https://img.shields.io/badge/Docker-Enabled-blue)

## Como Executar localmente

### Pré-requisitos / Ferramentas

- **Java 25** ou superior
- **Maven 3.10.2**
- **Git**
- **Docker** e **Docker Compose**
- **Kubernetes**


### 1.1. Preparação do Ambiente

* Clone e build do repositório:
```bash
git clone https://github.com/arthurjg/finart-bank-core.git

cd finart-bank-core
cd app
mvn package
docker build --build-arg ENV=dev -t finart-bank-core:0.0.1 .
```

### 1.2.1 Subir do Ambiente Via Docker/Docker-compose

* Execute o Docker Compose
```bash
cd ..
docker-compose up -d
```

### 1.3. Utilizar aplicação

### 1.3.1 Acessar Swagger

http://localhost:8081/swagger-ui/index.html#/

### 1.3.2 Autenticar

* aceesar o endpoint de autenticação - "autenticação controller - post"

* usuario: fgarage

* senha: 123456

* copiar o conteúdo do campo access_key

* utilizar no botão campo "authorize"

### 1.3.2 Utilizar funcionalidades

* criar: Cliente, Veículo, Servico, PeçasInsumos

* criar: Ordem Servico

* adicionar Servicos e peçasInsumos à Ordem de Servico e visualizar Orçamento

* aprovar Ordem de Serviço

## Notas da versão

### Nota versão 1.4.0 (Fase 4)

#### Objetivos/Entregáveis dessa Fase

- Refatoração/Separação de microserviços em: gestão OS, Billing e Execução OS;
- Refatoração/implementação de comunicação síncrona/assincrona e padrão SAGA;
- Implementação de testes unitários, BDD, cobertura de 80% e validação de qualidade com SonarQube;
- Pipelines/CI/CD com build, testes, qualidade com Sonar e deploy em Kubernetes  

## Detalhes/Entregáveis dessa Fase/Versão

### Documentação da API - Swagger

#### URL (Online)

http://localhost:8082/swagger-ui/index.html#/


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
