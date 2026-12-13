# FichaChef

> **Sistema de Gerenciamento de Cardápio, Receitas e Ingredientes para Restaurantes**

## Sobre o Projeto

O **FichaChef** é uma aplicação web *full stack* desenvolvida com foco em **Programação Orientada a Objetos (POO)** e arquitetura em camadas. O sistema realiza o gerenciamento completo (**CRUD**) de ingredientes, receitas (fichas técnicas padronizadas) e controle operacional de estoque com baixa atômica e trilha de auditoria de movimentações.

## Stack Tecnológica

O repositório está organizado em formato **monorepo**, dividindo claramente as responsabilidades entre API, interface web e infraestrutura:

### Backend (`fichachef-api`)

* **Linguagem & Runtime:** Java 25 LTS
* **Framework:** Spring Boot 4.2 (Spring Web + Bean Validation)
* **Gerenciador de Build:** Maven (Maven Wrapper incluído)
* **Persistência & ORM:** Spring Data JPA + Hibernate (`ddl-auto=validate`)
* **Banco de Dados:** MySQL 8.4 LTS (e H2 em modo MySQL no perfil `test`)
* **Migrations:** Flyway (`V1` e `V2`)
* **Documentação da API:** SpringDoc OpenAPI (Swagger UI)
* **Testes:** JUnit 5 + Mockito + MockMvc + Testes de Integração

### Frontend (`frontend` / `fichachef-web`)

* **Framework:** Angular 22 (Standalone Components, Signals e novo control flow)
* **Linguagem:** TypeScript
* **Renderização:** CSR (*Client-Side Rendering* / SPA)
* **Estilização:** CSS puro com Design Tokens (`tokens.css`, `base.css` e `patterns.css`)
* **Testes:** Vitest

### Infraestrutura

* **Containers:** Docker & Docker Compose (`mysql:8.4` + `phpmyadmin:5`)

## Estrutura do Repositório

```text
FichaChef/
├── fichachef-api/                           # API REST em Java 25 + Spring Boot 4.2
│   ├── src/
│   │   ├── main/java/br/com/fichachef/
│   │   │   ├── api/
│   │   │   │   ├── config/                  # CORS (parametrizável) e Swagger/OpenAPI
│   │   │   │   ├── controller/              # /api/ingredientes, /api/receitas, /api/movimentacoes
│   │   │   │   ├── dto/                     # DTOs agrupados por domínio (ingrediente, receita, movimentacao)
│   │   │   │   ├── exception/               # Exceções de domínio e GlobalExceptionHandler
│   │   │   │   ├── repository/              # Spring Data JPA + @EntityGraph + PESSIMISTIC_WRITE
│   │   │   │   └── service/                 # Regras de negócio, travas e transações atômicas
│   │   │   └── model/                       # Entidades JPA e enums (UnidadeMedida, TipoMovimentacao)
│   │   ├── main/resources/
│   │   │   ├── application.properties
│   │   │   └── db/migration/                # V1__create_initial_schema.sql e V2__add_unique_receitas_nome.sql
│   │   └── test/                            # Testes unitários, MockMvc e integração (H2 modo MySQL + Flyway)
│   └── pom.xml
├── frontend/                                # Aplicação SPA em Angular 22 + TypeScript + CSS puro
│   ├── src/
│   │   ├── styles/                          # tokens.css, base.css e patterns.css
│   │   └── app/
│   │       ├── core/                        # config, models, services (HttpClient/Toast) e utils
│   │       ├── shared/components/           # main-layout, sidebar, page-header/footer, modais e toasts
│   │       └── features/                    # cardapio, ingredientes e historico
│   └── package.json
├── docker-compose.yml                       # Infraestrutura Docker (MySQL 8.4 + phpMyAdmin)
├── .env.example                             # Modelo das variáveis do Compose
├── README-UI.md                             # Guia visual / Design System da interface
└── README.md
```

## Arquitetura do Domínio e Endpoints Principais

1. **Ingredientes (`/api/ingredientes`):**
   - `GET /api/ingredientes` (filtro opcional `?nome=`), `GET /api/ingredientes/{id}` (retorna também as receitas dependentes), `POST`, `PUT /{id}` e `DELETE /{id}`.
   - **Regras:** nome único, unidade padronizada (`KG`, `G`, `L`, `ML`, `UN`), entrada automática no histórico quando cadastrado com `saldoInicial > 0` e bloqueio de exclusão se utilizado em receitas ou com histórico de movimentações.

2. **Receitas / Cardápio (`/api/receitas`):**
   - `GET /api/receitas` (filtro opcional `?nome=`, calcula `disponivelParaPreparo`), `GET /api/receitas/{id}` (ficha técnica completa), `POST`, `PUT /{id}`, `DELETE /{id}` e `POST /api/receitas/{id}/preparar`.
   - **Regras:** nome único, preço positivo, mínimo de 1 ingrediente sem duplicidade na mesma receita (`uk_itens_receita_receita_ingrediente`), exclusão preservando ingredientes e histórico (`receita_id` passa a `NULL`), e preparo de porções em transação atômica protegida com `PESSIMISTIC_WRITE` ordenado por ID.

3. **Histórico e Movimentações (`/api/movimentacoes`):**
   - `GET /api/movimentacoes` (filtro opcional `?ingredienteId=`) e `POST /api/movimentacoes`.
   - **Regras:** lançamentos manuais de `ENTRADA`, `SAIDA` e `AJUSTE` (bloqueando `PREPARO` manual e saldos negativos).

## Como Executar o Projeto

### Pré-requisitos

* [Docker](https://www.docker.com/) e **Docker Compose** instalados.
* **Java 25+** (Maven Wrapper `./mvnw` já incluído).
* **Node.js 24 LTS** e **npm**.

### 1. Subir MySQL e phpMyAdmin

Na raiz do repositório (`FichaChef/`), crie o arquivo `.env` a partir do modelo e suba os containers:

```bash
cp .env.example .env
docker compose up -d
```

Serviços disponíveis:

* **Banco de Dados (MySQL 8.4):** `localhost:3306` (Database definido em `.env`, padrão `fichachef_db`)
* **phpMyAdmin:** `http://localhost:8081`

> Certifique-se de que nenhum outro serviço MySQL (como o do XAMPP) esteja ocupando a porta `3306` no host, ou ajuste `MYSQL_HOST_PORT` no `.env` e `SPRING_DATASOURCE_URL` no backend.

#### Acessando o banco pelo MySQL Workbench

| Campo | Valor |
| --- | --- |
| Host | `127.0.0.1` |
| Porta | `3306` (ou a definida em `MYSQL_HOST_PORT` no `.env`) |
| Usuário | definido em `MYSQL_USER` (ou `root`) |
| Senha | definida no arquivo `.env` |
| Database | definido em `MYSQL_DATABASE` (`fichachef_db`) |

### 2. Iniciar o Backend localmente

```bash
cd fichachef-api
.\mvnw.cmd spring-boot:run
```

* **API REST:** `http://localhost:8080`
* **Swagger UI:** `http://localhost:8080/swagger-ui.html`

> **Carga inicial automática (`DataSeeder`):** na primeira execução com o banco vazio, a API popula automaticamente 15 ingredientes, 5 receitas e movimentações iniciais de demonstração. Em reinicializações seguintes nenhum dado é duplicado (e o seed pode ser desativado com `APP_SEED_ENABLED=false`).

### 3. Iniciar o Frontend localmente

```bash
cd frontend
npm install
npm start
```

* **Aplicação Web:** `http://localhost:4200`

## Como Executar os Testes

### Backend (JUnit 5 + Mockito + MockMvc + Integração com H2/Flyway)

Não exige MySQL rodando (usa o perfil `test` com H2 em modo MySQL):

```bash
cd fichachef-api
.\mvnw.cmd test
```

### Frontend (Vitest + Build de Produção Angular)

```bash
cd frontend
npm test -- --watch=false
npm run build
```
