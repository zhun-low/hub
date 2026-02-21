# ForumHub

API REST para gerenciamento de tópicos de fórum desenvolvida como projeto de aprendizado em Spring Boot.

## 📋 Descrição

ForumHub é uma aplicação que permite criar, listar, atualizar e excluir tópicos de um fórum. A API oferece endpoints simples para realizar operações CRUD completas, sem autenticação.

## 🚀 Tecnologias Usadas

- **Java 17**
- **Spring Boot 3.2.2**
- **Maven**
- **Spring Web** - Para criar a API REST
- **Spring Data JPA** - Para persistência de dados
- **MySQL** - Banco de dados relacional
- **Flyway** - Versionamento e migração do banco de dados
- **Lombok** - Redução de código boilerplate
- **Validation** - Validação de dados

## 📦 Como Executar

### Pré-requisitos

- Java 17 ou superior instalado
- Maven instalado
- MySQL instalado e rodando
- Criar um banco de dados chamado `forumhub` (ou deixar a aplicação criar automaticamente)

### Configuração do Banco de Dados

Antes de executar, configure as credenciais do MySQL no arquivo `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/forumhub?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=root
```

### Executando a Aplicação

1. Clone o repositório ou extraia os arquivos do projeto

2. Navegue até a pasta do projeto:
```bash
cd "Forum HUB"
```

3. Execute o comando Maven para compilar e rodar:
```bash
mvn spring-boot:run
```

Ou compile e execute o JAR:
```bash
mvn clean package
java -jar target/forum-hub-1.0.0.jar
```

4. A aplicação estará disponível em: `http://localhost:8080`

## 🔐 Autenticação JWT

A API utiliza **JWT (JSON Web Token)** para autenticação. Para acessar os endpoints protegidos, você precisa:

### 1️⃣ Obter o Token (Fazer Login)

**Endpoint:** `POST /login`

**Credenciais padrão:**
- **Login:** `admin`
- **Senha:** `123456`

**Requisição:**
```bash
curl -X POST http://localhost:8080/login \
  -H "Content-Type: application/json" \
  -d '{
    "login": "admin",
    "senha": "123456"
  }'
```

**Resposta:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

### 2️⃣ Usar o Token nas Requisições

Todos os endpoints de `/topicos/**` exigem autenticação. Inclua o token no header:

```
Authorization: Bearer [SEU_TOKEN_AQUI]
```

**Exemplo:**
```bash
curl http://localhost:8080/topicos \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
```

**⏱️ Expiração:** O token expira em **1 hora**. Após isso, você precisa fazer login novamente.

---

## 📚 Endpoints da API

**⚠️ IMPORTANTE:** Todos os endpoints abaixo (exceto `/login`) exigem um token JWT válido no header `Authorization`.

### 1. Criar Tópico
**POST** `/topicos`

Cria um novo tópico no fórum.

**Body (JSON):**
```json
{
  "titulo": "Dúvida sobre Spring Boot",
  "mensagem": "Como configurar o banco de dados?",
  "autor": "João Silva",
  "curso": "Spring Boot"
}
```

**Resposta (201 Created):**
```json
{
  "id": 1,
  "titulo": "Dúvida sobre Spring Boot",
  "mensagem": "Como configurar o banco de dados?",
  "dataCriacao": "2026-02-20T10:30:00",
  "status": "ABERTO",
  "autor": "João Silva",
  "curso": "Spring Boot"
}
```

---

### 2. Listar Todos os Tópicos
**GET** `/topicos`

Retorna todos os tópicos cadastrados.

**Resposta (200 OK):**
```json
[
  {
    "id": 1,
    "titulo": "Dúvida sobre Spring Boot",
    "mensagem": "Como configurar o banco de dados?",
    "dataCriacao": "2026-02-20T10:30:00",
    "status": "ABERTO",
    "autor": "João Silva",
    "curso": "Spring Boot"
  }
]
```

---

### 3. Buscar Tópico por ID
**GET** `/topicos/{id}`

Retorna os detalhes de um tópico específico.

**Resposta (200 OK):**
```json
{
  "id": 1,
  "titulo": "Dúvida sobre Spring Boot",
  "mensagem": "Como configurar o banco de dados?",
  "dataCriacao": "2026-02-20T10:30:00",
  "status": "ABERTO",
  "autor": "João Silva",
  "curso": "Spring Boot"
}
```

---

### 4. Atualizar Tópico
**PUT** `/topicos/{id}`

Atualiza os dados de um tópico existente.

**Body (JSON):**
```json
{
  "titulo": "Dúvida sobre Spring Boot - RESOLVIDO",
  "mensagem": "Como configurar o banco de dados? Já consegui!",
  "autor": "João Silva",
  "curso": "Spring Boot"
}
```

**Resposta (200 OK):**
```json
{
  "id": 1,
  "titulo": "Dúvida sobre Spring Boot - RESOLVIDO",
  "mensagem": "Como configurar o banco de dados? Já consegui!",
  "dataCriacao": "2026-02-20T10:30:00",
  "status": "ABERTO",
  "autor": "João Silva",
  "curso": "Spring Boot"
}
```

---

### 5. Deletar Tópico
**DELETE** `/topicos/{id}`

Remove um tópico do sistema.

**Resposta (204 No Content)**

---

## ✅ Regras de Negócio

- **Autenticação obrigatória:** Todos os endpoints de tópicos exigem token JWT válido
- **Token expira em 1 hora:** Após expirar, é necessário fazer login novamente
- Todos os campos (titulo, mensagem, autor, curso) são obrigatórios ao criar/atualizar um tópico
- Não é permitido criar tópicos duplicados (com mesmo título E mensagem)
- A data de criação é gerada automaticamente
- O status padrão é "ABERTO"

## 🗂️ Estrutura do Projeto

```
src/main/java/com/forumhub/
├── controller/      # Controladores REST (TopicoController, AutenticacaoController)
├── service/         # Lógica de negócio (TopicoService, TokenService, AutenticacaoService)
├── repository/      # Acesso ao banco de dados (TopicoRepository, UsuarioRepository)
├── model/           # Entidades JPA (Topico, Usuario)
├── dto/             # Objetos de transferência de dados
└── security/        # Configurações de segurança e filtros JWT

src/main/resources/
├── application.properties     # Configurações da aplicação
└── db/migration/              # Scripts Flyway

docs/
└── EXPLICACAO_DO_PROJETO.md  # Documentação didática para estudo
```

## 📖 Documentação Adicional

- **[EXPLICACAO_DO_PROJETO.md](docs/EXPLICACAO_DO_PROJETO.md)** - Documentação completa e didática explicando como tudo funciona
- **[COMO-EXECUTAR.md](COMO-EXECUTAR.md)** - Guia detalhado de como executar o projeto
- **[EXEMPLOS-REQUISICOES.md](EXEMPLOS-REQUISICOES.md)** - Exemplos de requisições com curl

## 👨‍💻 Autor

Projeto desenvolvido como exercício de aprendizado de Spring Boot.

