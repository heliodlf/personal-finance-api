# 🚀 Personal Finance API com Spring Boot & Spring AI

> **Projeto de Desafio DIO (Digital Innovation One)**
> 
> API RESTful inteligente para gerenciamento de finanças pessoais desenvolvida com **Java 25**, **Spring Boot 4.0.5** e **Spring AI**. O sistema oferece suporte completo a cadastros e relatórios financeiros, consulta e automação via Inteligência Artificial Generativa em linguagem natural (texto e áudio) e execução autônoma de funções no sistema (Function Calling).

---

## 📌 Sumário
- [🎯 1. O que o Projeto Faz](#-1-o-que-o-projeto-faz)
- [⚙️ 2. Como Executar a Aplicação](#%EF%B8%8F-2-como-executar-a-aplica%C3%A7%C3%A3o)
- [✨ 3. Qual Melhoria foi Implementada](#-3-qual-melhoria-foi-implementada)
- [🛠️ 4. Tecnologias Utilizadas](#%EF%B8%8F-4-tecnologias-utilizadas)
- [🧪 5. Como Testar o Fluxo Principal](#-5-como-testar-o-fluxo-principal)
- [💡 6. O que Aprendi Durante o Desafio](#-6-o-que-aprendi-durante-o-desafio)
- [📸 7. Exemplos de Requisições, Testes e Anotações](#-7-exemplos-de-requisi%C3%A7%C3%B5es-testes-e-anota%C3%A7%C3%B5es)

---

## 🎯 1. O que o Projeto Faz

A **Personal Finance API** é uma solução completa para controle financeiro pessoal que integra operações financeiras tradicionais a recursos avançados de Inteligência Artificial Generativa.

### Principais Capacidades:
1. **Gestão Financeira REST (CRUD)**: Cadastra, lista, atualiza e remove transações do tipo `RECEITA` ou `DESPESA`, calculando saldos consolidados e acumulados.
2. **Relatórios Financeiros com Strategy Pattern**: Geração desacoplada de relatórios dinâmicos de saldo, total de receitas e total de despesas.
3. **Assistente Financeiro com IA Generativa (Spring AI)**:
   - **Perguntas por Texto**: Responde a dúvidas financeiras do usuário e consulta dados reais em tempo real.
   - **Comandos por Áudio**: Permite enviar arquivos de áudio (ex: mensagens de voz no formato `.wav`, `.mp3`) que são transcritos via **Whisper** e processados pela IA.
   - **Execução Real de Funções (Function Calling / Tool Execution)**: A IA não apenas responde textos, mas tem permissão para invocar métodos Java para **consultar saldo**, **somar despesas**, **somar receitas** ou até **cadastrar novas transações automaticamente no banco de dados**.

---

## ⚙️ 2. Como Executar a Aplicação

### 📋 Pré-requisitos
- **Java 25** instalado.
- **Maven 3.8+** (ou utilizar o wrapper `./mvnw` fornecido no repositório).
- **Python 3.x com OpenAI Whisper** (opcional para o recurso de transcrição de áudio):
  ```bash
  pip install -U openai-whisper
  ```
- **Ollama local** (ou chave da API OpenAI):
  ```bash
  ollama run llama3.1
  ```

---

### 🚀 Passo a Passo de Execução

1. **Clonar o Repositório**:
   ```bash
   git clone https://github.com/heliodlf/personal-finance-api.git
   cd personal-finance-api
   ```

2. **Configurar as Variáveis / Provedor de IA**:
   No arquivo `src/main/resources/application.properties`, certifique-se de que as propriedades do Spring AI / Ollama estejam ativas:
   ```properties
   spring.application.name=personal-finance-api
   
   # H2 Database em Memória
   spring.datasource.url=jdbc:h2:mem:financedb
   spring.datasource.driver-class-name=org.h2.Driver
   spring.datasource.username=sa
   spring.datasource.password=
   spring.h2.console.enabled=true
   spring.h2.console.path=/h2-console
   
   # Spring AI / Ollama
   spring.ai.ollama.base-url=http://localhost:11434
   spring.ai.ollama.chat.options.model=llama3.1:latest
   ```

3. **Compilar e Executar a Aplicação**:
   ```bash
   # No Linux/Mac:
   ./mvnw spring-boot:run

   # No Windows (PowerShell/CMD):
   .\mvnw.cmd spring-boot:run
   ```

4. **Acessar a Aplicação**:
   - **API Base:** `http://localhost:8080`
   - **Swagger UI (Documentação Interativa):** `http://localhost:8080/swagger-ui.html`
   - **Console do Banco H2:** `http://localhost:8080/h2-console` *(JDBC URL: `jdbc:h2:mem:financedb`, Usuário: `sa`, Senha em branco)*

---

## ✨ 3. Qual Melhoria foi Implementada

Partindo do projeto base de API financeiro, as seguintes **evoluções principais** foram desenvolvidas:

1. **Integração com Spring AI e Tool Execution (Function Calling)**:
   - Implementada a classe `@Component FinanceTools` utilizando a anotação `@Tool` do Spring AI.
   - A IA agora consegue invocar diretamente os serviços da aplicação (`consultarSaldo`, `consultarReceitas`, `consultarDespesas`, `cadastrarTransacao`).
   - Criado um **System Prompt rigoroso** no `AiService` com 10 regras de segurança para impedir alucinações, exigir confirmação de valores financeiros e rejeitar comandos ambíguos.

2. **Interface Multimodal com Transcrição de Áudio (Whisper + Python ProcessBuilder)**:
   - Criado o `AudioTranscriptionService` e o endpoint `POST /ia/audio`.
   - Suporta upload de arquivos de voz (`MultipartFile`), realiza a transcrição isolada em diretórios temporários via OpenAI Whisper com prompt inicial adaptado ao vocabulário financeiro em Português do Brasil (`pt-BR`), e repassa a transcrição ao agente de IA.

3. **Arquitetura Desacoplada e Design Patterns (Strategy Pattern)**:
   - Refatoração da camada de negócios aplicando **Strategy Pattern** (`TransactionStrategy`, `ReceitaStrategy`, `DespesaStrategy`, `SaldoStrategy`), isolando o cálculo de relatórios financeiros e garantindo o princípio Open/Closed (SOLID).
   - Uso rigoroso de DTOs (`TransactionRequestDTO`, `TransactionResponseDTO`, `SaldoResponseDTO`) e Mappers para evitar o vazamento de entidades de domínio para a camada web.

---

## 🛠️ 4. Tecnologias Utilizadas

| Tecnologia | Versão / Função |
|---|---|
| **Java** | 25 (Linguagem Principal) |
| **Spring Boot** | 4.0.5 (Framework Web REST) |
| **Spring AI** | 2.0.1 (Integração com LLMs e Function Calling) |
| **Ollama / Llama 3.1** | Modelo LLM local para raciocínio e execução de ferramentas |
| **OpenAI Whisper** | Transcrição de áudio e fala para texto em PT-BR |
| **Spring Data JPA & Hibernate** | ORM e persistência de dados |
| **H2 Database** | Banco de dados relacional em memória |
| **Springdoc OpenAPI (Swagger UI)** | Documentação interativa dos endpoints |
| **Jakarta Bean Validation** | Validação declarativa de entrada de dados |
| **Lombok** | Redução de código boilerplate |
| **JUnit 5 & Mockito** | Testes unitários para regras de negócio e serviços |

---

## 🧪 5. Como Testar o Fluxo Principal

Você pode testar todos os fluxos utilizando o **Swagger UI**, **Postman**, **Insomnia** ou **cURL**.

### 🔹 Fluxo 1: Gestão Financeira REST Tradicional

1. **Cadastrar uma Receita**:
   - **POST** `/transacoes`
   - **Body (JSON)**:
     ```json
     {
       "description": "Salário Mensal",
       "amount": 4500.00,
       "type": "RECEITA",
       "category": "Trabalho",
       "date": "2025-07-01"
     }
     ```

2. **Cadastrar uma Despesa**:
   - **POST** `/transacoes`
   - **Body (JSON)**:
     ```json
     {
       "description": "Supermercado",
       "amount": 350.50,
       "type": "DESPESA",
       "category": "Alimentação",
       "date": "2025-07-02"
     }
     ```

3. **Consultar o Saldo Consolidado**:
   - **GET** `/transacoes/saldo` ou **GET** `/relatorios/saldo`
   - **Resposta Esperada**:
     ```json
     {
       "saldo": 4149.50
     }
     ```

---

### 🔹 Fluxo 2: Assistente Inteligente por Texto (Spring AI)

1. **Consultar Saldo em Linguagem Natural**:
   - **POST** `/ia`
   - **Body (JSON)**:
     ```json
     {
       "pergunta": "Qual é o meu saldo atual?"
     }
     ```
   - **Funcionamento**: A IA identifica a intenção, dispara automaticamente a função `consultarSaldo()` via `@Tool` e responde em JSON (`{ "resposta": "..." }`) com o saldo real do banco H2.

2. **Cadastrar Transação via IA**:
   - **POST** `/ia`
   - **Body (JSON)**:
     ```json
     {
       "pergunta": "Cadastre uma despesa de 50 reais com Uber hoje"
     }
     ```
   - **Funcionamento**: A IA interpreta os parâmetros (usando a data atual injetada no System Prompt), executa `cadastrarTransacao(descricao="Uber", valor=50.0, tipo=DESPESA, categoria="Transporte", data=...)` e retorna a confirmação em JSON com o ID gerado.

---

### 🔹 Fluxo 3: Assistente Inteligente por Áudio (Whisper + Spring AI)

1. **Enviar Comando de Voz**:
   - **POST** `/ia/audio`
   - **Header**: `Content-Type: multipart/form-data`
   - **Body (Form-Data)**: `arquivo` -> selecione um arquivo de áudio (ex: `comando_voz.wav`) gravado com a frase: *"Cadastre uma receita de 1000 reais de bônus no dia 2025-07-05"*.
   - **Resposta Esperada (JSON)**:
     ```json
     {
       "transcricao": "Cadastre uma receita de 1000 reais de bônus no dia 2025-07-05",
       "resposta": "Transação cadastrada com sucesso. ID: 3"
     }
     ```

---

## 💡 6. O que Aprendi Durante o Desafio

Durante o desenvolvimento desta aplicação inteligente com Spring Boot e Spring AI, os principais aprendizados foram:

1. **Integração Prática do Spring AI**: Entendimento de como o `ChatClient` do Spring AI abstrai a comunicação com LLMs (Ollama, OpenAI) de maneira nativa e fluida no ecossistema Spring.
2. **Conceito de Function Calling / Tool Execution**: Aprendi como estender o poder de uma IA permitindo que ela execute métodos Java anotados com `@Tool`, transformando a IA de um simples gerador de texto em um **agente ativo de automação de software**.
3. **Engenharia de Prompts para APIs Corporativas**: Compreendi a relevância de criar System Prompts determinísticos e diretivas rígidas para evitar alucinações de valores monetários e garantir a segurança das operações no banco de dados.
4. **Processamento Multimodal (Áudio + Texto)**: Como integrar o Spring Boot com ferramentas de Inteligência Artificial externas (Whisper em Python) via `ProcessBuilder` de forma isolada e segura usando diretórios temporários.
5. **Arquitetura Limpa e Design Patterns**: Consolidação do **Strategy Pattern** para desacoplamento de cálculos e manutenção do princípio da responsabilidade única nas camadas da aplicação.

---

## 📸 7. Exemplos de Requisições, Testes e Anotações

### 🧪 Testes Unitários Automatizados
A aplicação conta com testes unitários cobrindo as regras de negócio da camada de serviços (`TransactionServiceTest` e `PersonalFinanceApiApplicationTests`).

Para rodar a suíte de testes:
```bash
./mvnw test
```

**Resultado dos Testes**:
```text
[INFO] Running com.heliodlf.personal_finance_api.PersonalFinanceApiApplicationTests
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 6.002 s
[INFO] Running com.heliodlf.personal_finance_api.service.TransactionServiceTest
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.199 s
[INFO] ------------------------------------------------------------------------
[INFO] BUILD SUCCESS
[INFO] ------------------------------------------------------------------------
```

---

### 💻 Exemplos em cURL para Testes Rápidos

#### 1. Criar Transação (REST)
```bash
curl -X POST http://localhost:8080/transacoes \
  -H "Content-Type: application/json" \
  -d '{
    "description": "Consultoria TI",
    "amount": 2500.00,
    "type": "RECEITA",
    "category": "Serviços",
    "date": "2025-07-10"
  }'
```

#### 2. Pergunta por Texto ao Agente de IA
```bash
curl -X POST http://localhost:8080/ia \
  -H "Content-Type: application/json" \
  -d '{
    "pergunta": "Quanto eu tenho de saldo e quais são minhas receitas?"
  }'
```

#### 3. Pergunta por Áudio
```bash
curl -X POST http://localhost:8080/ia/audio \
  -F "arquivo=@/caminho/para/seu_audio.wav"
```

---

## 👨‍💻 Autor

**Helio Lima**

[![GitHub](https://img.shields.io/badge/GitHub-heliodlf-181717?style=flat&logo=github)](https://github.com/heliodlf)

---

> Desafio concluído com sucesso para a trilha de **Spring Boot & Spring AI** da **DIO (Digital Innovation One)**! 🚀
