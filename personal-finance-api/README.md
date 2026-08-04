# 📌 Personal Finance API

API RESTful desenvolvida com **Java 17** e **Spring Boot 3.3.5** para gerenciamento de finanças pessoais. O projeto aplica boas práticas de desenvolvimento de software, incluindo arquitetura em camadas, tratamento global de exceções, validação de dados e o **Design Pattern Strategy** para cálculo de relatórios financeiros.

---

## 🚀 Tecnologias Utilizadas

| Tecnologia | Versão / Descrição |
|---|---|
| Java | 17 |
| Spring Boot | 3.3.5 |
| Spring Data JPA | Persistência e abstração de repositórios |
| Hibernate | ORM — implementação padrão do JPA |
| H2 Database | Banco de dados em memória para desenvolvimento |
| Maven | Gerenciamento de dependências e build |
| Jakarta Bean Validation | Validação declarativa de dados de entrada |
| Lombok | Geração de código boilerplate |
| BigDecimal | Precisão em cálculos monetários |
| Strategy Pattern | Design Pattern para relatórios financeiros |
| Springdoc OpenAPI | Documentação de API interativa (Swagger UI) |
| JUnit 5 & Mockito | Testes unitários para regras de negócio |

---

## 📂 Estrutura do Projeto

```
src/main/java/com/heliodlf/personal_finance_api/
│
├── config/            # Configuração do Swagger/OpenAPI
├── controller/        # Camada de apresentação — recebe e responde requisições HTTP
├── dto/               # Objetos de transferência de dados (Request / Response)
├── exception/         # Tratamento global de exceções (@ControllerAdvice)
├── mapper/            # Mapeamento e conversão entre Entidades e DTOs
├── model/             # Entidades JPA e enumerações
├── repository/        # Interfaces de acesso a dados (Spring Data JPA)
├── service/           # Regras de negócio
└── strategy/          # Implementações do Design Pattern Strategy
```

---

## ⚙️ Como Executar o Projeto

**Pré-requisitos:** Java 17 e Maven instalados.

```bash
# 1. Clonar o repositório
git clone https://github.com/heliodlf/personal-finance-api.git

# 2. Acessar o diretório
cd personal-finance-api

# 3. Executar a aplicação
./mvnw spring-boot:run
```

Após a inicialização, a API e documentação estarão disponíveis em:

- **API:** `http://localhost:8080`
- **Swagger UI (Documentação Interativa):** `http://localhost:8080/swagger-ui.html`
- **H2 Console:** `http://localhost:8080/h2-console`

> No H2 Console, utilize `jdbc:h2:mem:financedb` como JDBC URL, sem senha.

---

## 📌 Endpoints

### Transações — `/transacoes`

| Método | Endpoint | Descrição |
|---|---|---|
| `GET` | `/transacoes` | Lista todas as transações |
| `GET` | `/transacoes/{id}` | Busca uma transação por ID |
| `POST` | `/transacoes` | Cadastra uma nova transação |
| `PUT` | `/transacoes/{id}` | Atualiza uma transação existente |
| `DELETE` | `/transacoes/{id}` | Remove uma transação por ID |
| `GET` | `/transacoes/saldo` | Retorna o saldo atual (receitas − despesas) |

### Relatórios — `/relatorios`

| Método | Endpoint | Descrição |
|---|---|---|
| `GET` | `/relatorios/receitas` | Retorna o total de receitas |
| `GET` | `/relatorios/despesas` | Retorna o total de despesas |
| `GET` | `/relatorios/saldo` | Retorna o saldo calculado via Strategy |

---

## 📥 Exemplo de Requisição

**POST** `/transacoes`

```json
{
  "description": "Salário mensal",
  "amount": 5000.00,
  "type": "RECEITA",
  "category": "Renda",
  "date": "2025-07-01"
}
```

> O campo `type` aceita os valores `RECEITA` ou `DESPESA`.

---

## 📤 Exemplo de Resposta

```json
{
  "id": 1,
  "description": "Salário mensal",
  "amount": 5000.00,
  "type": "RECEITA",
  "category": "Renda",
  "date": "2025-07-01"
}
```

---

## 🏗 Arquitetura

A aplicação segue o padrão de **arquitetura em camadas**, promovendo separação de responsabilidades e facilidade de manutenção:

```
Controller (DTOs) ← Recebe requisições HTTP e retorna respostas (DTOs)
    │
    ▼
Mapper            ← Converte entre DTOs e Entidades de banco
    │
    ▼
Service           ← Orquestra as regras de negócio
    │
    ▼
Strategy          ← Executa cálculos financeiros de forma intercambiável
    │
    ▼
Repository        ← Abstrai o acesso ao banco de dados
    │
    ▼
H2 Database       ← Armazena os dados em memória
```

---

## 🎯 Design Patterns

### Strategy Pattern

A camada `strategy` implementa o **Strategy Pattern** para desacoplar os algoritmos de cálculo financeiro do serviço que os consome.

| Classe | Responsabilidade |
|---|---|
| `TransactionStrategy` | Interface que define o contrato `calcular(List<Transaction>)` |
| `ReceitaStrategy` | Implementação que soma todas as transações do tipo `RECEITA` |
| `DespesaStrategy` | Implementação que soma todas as transações do tipo `DESPESA` |
| `SaldoStrategy` | Reutiliza `ReceitaStrategy` e `DespesaStrategy` para calcular o saldo líquido |
| `FinancialReportService` | Consome as estratégias para gerar relatórios financeiros |

**Benefícios obtidos:**

- **Baixo acoplamento** — o serviço depende da abstração, não das implementações concretas
- **Extensibilidade** — novos tipos de cálculo me podem ser adicionados sem alterar o código existente
- **Manutenção simplificada** — cada algoritmo é isolado em sua própria classe
- **Adesão ao princípio Open/Closed (SOLID)** — aberto para extensão, fechado para modificação

---

## ✅ Funcionalidades

- [x] Cadastro de receitas
- [x] Cadastro de despesas
- [x] Listagem de transações
- [x] Busca por ID
- [x] Atualização de transações
- [x] Remoção de transações
- [x] Cálculo de saldo
- [x] Relatório de receitas
- [x] Relatório de despesas
- [x] Relatório de saldo
- [x] Validação de dados de entrada
- [x] Tratamento global de exceções
- [x] Strategy Pattern
- [x] Separação de camadas com DTOs e Mappers
- [x] Documentação interativa com Swagger UI / OpenAPI
- [x] Testes unitários de Service com JUnit 5 e Mockito

---

## 📈 Próximas Melhorias

| # | Melhoria |
|---|---|
| 1 | Autenticação e autorização com **Spring Security + JWT** |
| 2 | Containerização com **Docker** |
| 3 | Migração para banco de dados relacional (**MySQL / PostgreSQL**) |
| 4 | **Deploy** em ambiente de nuvem (Railway, Render ou AWS) |

---

## 👨‍💻 Autor

**Helio Lima**

[![GitHub](https://img.shields.io/badge/GitHub-heliodlf-181717?style=flat&logo=github)](https://github.com/heliodlf)

---

> Este projeto foi desenvolvido com foco no estudo de **arquitetura em camadas**, **APIs REST** e **aplicação de Design Patterns** utilizando o ecossistema Spring Boot. O objetivo é consolidar boas práticas de engenharia de software em um contexto realista e progressivo.
