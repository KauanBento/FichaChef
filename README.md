# FichaChef

> **Sistema de Gerenciamento de Cardápio, Receitas e Ingredientes para Restaurantes**

## Sobre o Projeto

O **FichaChef** é uma aplicação web *full stack* desenvolvida com foco em **Programação Orientada a Objetos (POO)** e arquitetura em camadas. O objetivo central do sistema é realizar o gerenciamento completo (**CRUD**) de ingredientes, receitas e controle operacional de estoque, garantindo que cada prato do restaurante possua uma **ficha técnica padronizada** (com proporções exatas e modo de preparo detalhado), preço de cardápio definido e rigorosa **integridade referencial** entre os insumos utilizados.

> **Estado atual:** o esqueleto dos dois projetos (Spring Boot e Angular) e a infraestrutura Docker já estão criados. As funcionalidades de CRUD serão implementadas incrementalmente.

## Stack Tecnológica

O repositório está organizado em formato **monorepo**, dividindo claramente as responsabilidades entre API, interface web e infraestrutura:

### Backend (`fichachef-api` — pacote `br.com.fichachef.api`)

* **Linguagem & Runtime:** Java 25 LTS (JVM Eclipse Temurin)

* **Framework:** Spring Boot (Spring Web + Bean Validation)

* **Gerenciador de Build:** Maven

* **Persistência & ORM:** Spring Data JPA + Hibernate

* **Banco de Dados:** MySQL 8.4 LTS

* **Migrations:** Flyway (versionamento de schema SQL)

* **Documentação da API:** SpringDoc OpenAPI (Swagger UI)

* **Testes:** JUnit 5 + Mockito + MockMvc

### Frontend (`fichachef-web`)

* **Framework:** Angular 22 (Standalone Components)

* **Linguagem:** TypeScript

* **Renderização:** CSR (*Client-Side Rendering* / SPA)

* **Estilização:** CSS

* **Testes:** Vitest

* **Servidor Web (Produção/Docker):** Nginx

### Infraestrutura

* **Containers:** Docker & Docker Compose

## Estrutura do Repositório

```
FichaChef/
├── fichachef-api/               # API REST em Java + Spring Boot (br.com.fichachef.api)
│   ├── src/
│   │   ├── main/java/br/com/fichachef/api/
│   │   │   ├── config/          # Configurações de CORS e Swagger/OpenAPI
│   │   │   ├── controller/      # Endpoints REST (/api/ingredientes, /api/receitas, etc.)
│   │   │   ├── dto/             # Objetos de transferência e validações
│   │   │   │   ├── request/
│   │   │   │   └── response/
│   │   │   ├── entity/          # Entidades JPA (Ingrediente, Receita, ItemReceita)
│   │   │   ├── exception/       # Tratamento global de erros (@RestControllerAdvice)
│   │   │   ├── mapper/          # Conversão entre entidades e DTOs
│   │   │   ├── repository/      # Interfaces Spring Data JPA
│   │   │   └── service/         # Regras de negócio, travas de integridade e transações
│   │   └── main/resources/
│   │       ├── application.properties
│   │       └── db/migration/    # Scripts SQL versionados pelo Flyway
│   ├── Dockerfile
│   └── pom.xml
├── frontend/                    # Aplicação SPA em Angular 22 + TypeScript
│   ├── src/app/
│   │   ├── core/                # Models (interfaces) e Services (HttpClient)
│   │   ├── shared/              # Layout base, sidebar, modais e notificações
│   │   └── features/            # Módulos de Cardápio, Ingredientes e Histórico
│   ├── Dockerfile
│   ├── nginx.conf
│   └── package.json
├── docker-compose.yml           # Orquestração completa (MySQL + API + Frontend)
├── .env.example                 # Modelo das variáveis do Compose
├── LICENSE                      # Licença MIT
└── README.md

```

## Arquitetura do Domínio

O modelo de dados é estruturado em módulos integrados que refletem a rotina real de uma cozinha profissional:

1. **Cadastro de Ingrediente (Módulo de Ingredientes):**
   Catálogo padronizado de insumos da cozinha contendo `ID` único, `Nome`, `Unidade de Medida` padronizada (`KG`, `G`, `L`, `ML` ou `UN`) e controle de saldo em estoque.

2. **Cadastro de Receita (Módulo de Cardápio / Receitas):**
   Representa o prato final servido ao cliente, armazenando `ID` único, `Nome da Receita`, `Modo de Preparo` passo a passo, `Preço de Venda` e sua composição de ingredientes.

3. **Item da Receita (Entidade Associativa):**
   Faz a ligação entre uma Receita e um Ingrediente existente no catálogo, registrando a `Quantidade Utilizada` exata para aquele prato.

4. **Preparo e Histórico de Movimentações:**
   Permite executar o preparo de porções de um prato descontando automaticamente os insumos do estoque de forma atômica, além de registrar entradas de compra e ajustes.

## Matriz de CRUD e Regras de Negócio

O sistema implementa validações tanto na interface quanto na camada de serviço e banco de dados para proteger a consistência das informações:

| Operação | Módulo de Ingredientes | Módulo de Receitas | 
| ----- | ----- | ----- | 
| **Cadastrar (`Create`)** | Solicita nome e unidade de medida. **Regra:** Não permite nome vazio nem o cadastro de dois ingredientes com o mesmo nome. | Solicita nome, modo de preparo, preço de venda e lista de ingredientes com quantidades. **Regra:** Preço de venda deve ser maior que zero e a receita exige pelo menos 1 ingrediente com quantidade positiva. | 
| **Listar Todos (`Read`)** | Exibe lista limpa com ID, Nome, Unidade de Medida e saldo atual de todos os insumos cadastrados. | Exibe o cardápio com ID, Nome do Prato, Preço de Venda, disponibilidade e total de ingredientes por receita. | 
| **Buscar por ID (`Read`)** | Exibe os dados completos do insumo e a lista de receitas onde ele está sendo utilizado. | Abre a **Ficha Técnica Completa**: nome, preço de venda, modo de preparo e tabela detalhada de ingredientes com suas quantidades. | 
| **Editar (`Update`)** | Permite corrigir nome ou unidade de medida. **Regra:** Como as receitas referenciam o ID do ingrediente, qualquer alteração reflete automaticamente em todas as fichas técnicas vinculadas. | Permite alterar nome, modo de preparo, preço de venda, além de adicionar novos ingredientes, editar quantidades ou remover itens da composição. | 
| **Remover (`Delete`)** | Exclui o ingrediente pelo ID. **Trava de Proteção:** Verifica se alguma receita utiliza o insumo; se estiver em uso, bloqueia a exclusão e lista as receitas dependentes. | Exclui a receita pelo ID e remove seus vínculos de itens associados, mantendo todos os ingredientes intactos no catálogo. | 

## Exemplo Prático de Funcionamento

1. **Cadastro de Insumos no Módulo de Ingredientes:**

   * `[ID 1]` **Pão de Brioche** (`UN`)

   * `[ID 2]` **Carne Bovina** (`KG`)

   * `[ID 3]` **Queijo Cheddar** (`KG`)

2. **Criação da Ficha Técnica no Módulo de Receitas:**

   * **Prato:** `X-Burger FichaChef` — **Preço de Venda:** `R$ 28,00`

   * **Composição:**

     * `1 UN` de Pão de Brioche

     * `0,150 KG` de Carne Bovina

     * `0,040 KG` de Queijo Cheddar

3. **Travas de Integridade em Ação:**

   * **Prevenção de Duplicidade na Receita:** Ao tentar adicionar *Queijo Cheddar* uma segunda vez na mesma receita, o sistema bloqueia a duplicidade de linha (orientando a edição da quantidade existente ou somando os valores).

   * **Bloqueio de Exclusão de Insumo em Uso:** Ao tentar excluir o `[ID 2] Carne Bovina` no módulo de ingredientes, o sistema impede a operação e retorna o aviso:

     > *"Não é possível excluir: ingrediente utilizado na receita X-Burger FichaChef."*

## 🚀 Como Executar o Projeto

### Pré-requisitos

* [Docker](https://www.docker.com/) e **Docker Compose** instalados.

* *(Opcional para desenvolvimento local)* Java 25+, Maven 3.9+ e Node.js 24 LTS.

### Opção 1: Subindo tudo com Docker (Recomendado)

Na raiz do repositório (`FichaChef/`), crie o arquivo de variáveis e suba os containers:

```bash
cp .env.example .env
docker compose up --build
```

Para parar os containers:

```bash
docker compose down
```

Após a inicialização dos containers, os serviços estarão disponíveis nos seguintes endereços:

* **Aplicação Web (Frontend Angular):** `http://localhost:4200`

* **API REST (Backend Spring Boot):** `http://localhost:8080`

* **Documentação Interativa (Swagger UI):** `http://localhost:8080/swagger-ui.html`

* **Banco de Dados (MySQL 8.4):** `localhost:3307` (Database: `fichachef_db`)

* **phpMyAdmin:** `http://localhost:8081`

> A porta **3307** é usada no host para não conflitar com o MySQL do XAMPP, que ocupa a 3306. Dentro da rede Docker a API continua falando com o MySQL na 3306.

#### Acessando o banco pelo phpMyAdmin

Abra `http://localhost:8081`. O container já entra como `root` (senha definida em `.env`) e mostra o banco `fichachef_db`.

#### Acessando o banco pelo MySQL Workbench

| Campo | Valor |
|---|---|
| Host | `127.0.0.1` |
| Porta | `3307` |
| Usuário | `fichachef` (ou `root`) |
| Senha | a definida em `.env` |
| Database | `fichachef_db` |

Comandos úteis:

```bash
docker compose ps              # status dos containers
docker compose logs -f api     # logs da API
docker compose down            # para tudo (mantém os dados)
docker compose down -v         # para tudo e apaga o volume do banco
```

### Opção 2: Execução Local (Desenvolvimento)

1. **Suba apenas o banco de dados MySQL via Docker:**

   ```
   docker compose up -d mysql
   
   ```

2. **Inicie o Backend (em outro terminal):**

   ```
   cd fichachef-api
   ./mvnw spring-boot:run
   
   ```

3. **Inicie o Frontend (em outro terminal):**

   ```
   cd frontend
   npm install
   npm start
   
   ```