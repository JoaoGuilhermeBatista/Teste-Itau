# 📝 Desafio Técnico Itaú — Java10X

API REST para **registro de transações financeiras** e **cálculo de estatísticas em tempo real** (janela dos últimos N segundos), mantendo todos os dados **apenas em memória**.

Este projeto é a resolução do desafio técnico proposto no curso **Java10X**, baseado em um processo seletivo real do **Itaú Unibanco**.

---

## 📌 Contexto do desafio

- API **REST**, comunicação **exclusivamente em JSON** (request e response).
- **Sem banco de dados** e **sem cache externo** — os dados vivem somente na memória da aplicação e são perdidos ao reiniciar.
- Nomes de **endpoints** e **campos** seguidos exatamente como especificado.
- O enunciado original pede a API publicamente acessível para avaliação automatizada; **neste projeto não há deploy** — a execução é **somente local** (ver seção [Como rodar](#️-como-rodar)).

---

## 🧰 Tecnologias e pré-requisitos

| Item | Versão |
|------|--------|
| Java (JDK) | **21** |
| Spring Boot | **4.0.6** |
| Maven | Wrapper incluído (`./mvnw`) — não precisa instalar |
| Build tool | Maven |

Dependências principais:

- `spring-boot-starter-webmvc` — camada REST
- `spring-boot-starter-validation` — Bean Validation (Hibernate Validator)
- `springdoc-openapi-starter-webmvc-ui` — Swagger / OpenAPI
- `spring-boot-starter-webmvc-test` — JUnit 5 (Jupiter), Mockito, AssertJ, MockMvc
- `lombok` — redução de boilerplate (`@Data`, `@Slf4j`, etc.)

**Pré-requisitos para rodar localmente:**

- JDK 21 instalado (`java -version` deve apontar para 21).
- Porta **8081** livre (configurada em `application.yml` — a `8080` costuma ficar ocupada por outras aplicações).
- Acesso à internet no primeiro build (download de dependências).

---

## 🗂️ Estrutura do projeto

```
src/main/java/dev/java10x/itaujava10x/
├── ItauJava10xApplication.java        # bootstrap + @ConfigurationPropertiesScan
├── Transacoes/
│   ├── TransacaoController.java        # POST /transacao, DELETE /transacao
│   ├── TransacaoService.java           # validações de regra de negócio
│   ├── TransacaoRepository.java        # armazenamento em memória (List) + cálculo
│   └── TransacaoRequest.java           # DTO de entrada (valor, dataHora)
└── Estatisticas/
    ├── EstatisticaController.java      # GET /estatistica
    ├── EstatisticaDTO.java             # DTO de saída (count, sum, avg, min, max)
    └── EstatisticasProperties.java     # configuração da janela + validação

src/main/resources/
└── application.yml                     # server.port + estatistica.segundos
```

---

## ⚙️ Configuração

Configuração da aplicação em `application.yml`:

```yaml
server:
  port: 8081        # porta HTTP (8080 costuma estar em uso)

estatistica:
  segundos: 60      # tamanho da janela considerada nas estatísticas
```

O tamanho da janela de tempo considerada nas estatísticas é **configurável**.

Também pode ser sobrescrito por variável de ambiente ou argumento:

```bash
# variável de ambiente
ESTATISTICA_SEGUNDOS=30 ./mvnw spring-boot:run

# argumento da JVM / aplicação
java -jar target/itauJava10x-0.0.1-SNAPSHOT.jar --estatistica.segundos=30
```

### Validação da configuração (Desafio extra 1)

`EstatisticasProperties` é um `record` com `@Validated`:

```java
@Validated
@ConfigurationProperties(prefix = "estatistica")
public record EstatisticasProperties(
        @NotNull
        @Positive(message = "Segundos devem ser maior que 0")
        Integer segundos
) {}
```

Se `estatistica.segundos` estiver **ausente, nulo ou ≤ 0**, a aplicação **não inicia** (falha no startup com mensagem de erro clara).

---

## 🚀 Endpoints

Base URL local: `http://localhost:8081`

### 1. `POST /transacao` — registrar transação

**Request:**

```json
{
  "valor": 123.45,
  "dataHora": "2020-08-07T12:34:56.789-03:00"
}
```

| Campo | Tipo | Regras |
|-------|------|--------|
| `valor` | `Double` | Obrigatório, `>= 0` |
| `dataHora` | `OffsetDateTime` (ISO 8601) | Obrigatório, **não pode estar no futuro**; qualquer momento no passado é aceito |

**Respostas:**

| Status | Quando |
|--------|--------|
| `201 Created` | Transação válida e armazenada (sem corpo) |
| `422 Unprocessable Entity` | JSON bem formado, mas alguma regra de negócio violada |
| `400 Bad Request` | JSON inválido ou malformado |

### 2. `DELETE /transacao` — limpar transações

Remove **todas** as transações da memória.

| Status | Quando |
|--------|--------|
| `200 OK` | Sempre que a limpeza é executada (sem corpo) |

### 3. `GET /estatistica` — estatísticas da janela

Calcula as estatísticas considerando **apenas as transações dos últimos `estatistica.segundos` segundos**.

**Response:**

```json
{
  "count": 10,
  "sum": 1234.56,
  "avg": 123.456,
  "min": 12.34,
  "max": 123.56
}
```

Se **não houver transações** na janela, todos os campos retornam `0`.

Cálculo feito com `DoubleSummaryStatistics` a partir do stream de transações filtradas por `dataHora >= agora - N segundos`.

---

## 🏗️ Como buildar

```bash
# compilar e empacotar (gera o .jar em target/)
./mvnw clean package

# apenas compilar, sem rodar testes
./mvnw clean package -DskipTests
```

Artefato gerado: `target/itauJava10x-0.0.1-SNAPSHOT.jar`

---

## ▶️ Como rodar

**Opção A — via Maven (desenvolvimento):**

```bash
./mvnw spring-boot:run
```

**Opção B — via JAR:**

```bash
./mvnw clean package -DskipTests
java -jar target/itauJava10x-0.0.1-SNAPSHOT.jar
```

A aplicação sobe em `http://localhost:8081`.

**Teste rápido:**

```bash
# registrar uma transação (use uma data no passado)
curl -i -X POST http://localhost:8081/transacao \
  -H "Content-Type: application/json" \
  -d '{"valor": 100.50, "dataHora": "'"$(date -u -d '-5 seconds' +%Y-%m-%dT%H:%M:%S.%3NZ)"'"}'

# consultar estatísticas
curl -s http://localhost:8081/estatistica

# limpar tudo
curl -i -X DELETE http://localhost:8081/transacao
```

---

## 🧪 Como testar

```bash
# rodar toda a suíte de testes
./mvnw test
```

Stack de testes disponível: **JUnit 5 (Jupiter)**, **Mockito**, **AssertJ** e **MockMvc** (via `spring-boot-starter-webmvc-test`).

---

## 📚 Documentação da API (Swagger / OpenAPI)

Com a aplicação rodando:

- **Swagger UI:** http://localhost:8081/swagger-ui.html
- **OpenAPI JSON:** http://localhost:8081/v3/api-docs

---

## 📜 Logs (Desafio extra 2)

A aplicação registra logs em pontos-chave:

- **Criação de transação** — log de sucesso com `valor` e `dataHora`.
- **Erros** — falhas de validação (com a mensagem do erro) e erros inesperados (com stack trace).
- **Cálculo de estatísticas** — log informando a janela de tempo considerada.
- **Limpeza de transações** — log antes/depois do `DELETE /transacao`.

Convenção usada com SLF4J:

```java
log.info("Transação criada com sucesso: valor={}, dataHora={}", valor, dataHora);
log.error("Erro em uma ou mais validações: {}", exception.getMessage());
log.error("Erro inesperado ao criar transação", exception); // exceção como último argumento => stack trace
```

---

## 🌐 Deploy

**Não há deploy.** Este projeto roda **apenas localmente** — o foco é o exercício de código do curso, não a publicação. Para executar, siga a seção [Como rodar](#️-como-rodar); a API fica disponível em `http://localhost:8081`.

---

## ✅ Checklist do desafio

### Requisitos obrigatórios

- [x] API REST, somente JSON
- [x] Sem banco de dados / sem cache externo / dados em memória
- [x] `POST /transacao` com validações e status `201` / `422` / `400`
- [x] `DELETE /transacao` retornando `200 OK`
- [x] `GET /estatistica` com janela dos últimos 60s e caso vazio zerado
- [x] Nomes de endpoints e campos exatamente como especificado
- [ ] API publicamente acessível — **fora de escopo:** execução somente local

### Diferenciais implementados

- [x] Documentação da API com Swagger / OpenAPI
- [x] README com build, execução e testes
- [x] Tempo da estatística configurável (`estatistica.segundos`)
- [x] **Desafio 1:** validação do tempo mínimo da janela (`@NotNull` + `@Positive` via `@ConfigurationProperties`)
- [x] **Desafio 2:** logs de criação de transação, erros e cálculo de estatísticas em toda a aplicação
- [x] **Desafio 3:** dependências de Swagger e JUnit adicionadas

### Ainda não implementados (backlog de diferenciais)

- [ ] Testes automatizados cobrindo regras de negócio e casos de borda
- [ ] Healthcheck / Spring Actuator
- [ ] Medição e log do tempo de cálculo das estatísticas
- [ ] Tratamento de erros centralizado com `@ControllerAdvice`

> `Dockerfile` e deploy em nuvem estão **fora de escopo** — a aplicação roda somente localmente.

---

## 📖 Referência

- Repositório: https://github.com/JoaoGuilhermeBatista/Teste-Itau
- Curso: **Java10X**
