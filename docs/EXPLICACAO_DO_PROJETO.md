# 📚 EXPLICAÇÃO DO PROJETO ForumHub

## 🎯 Para que serve este documento?

Este documento foi criado para **você estudar e entender** como o projeto ForumHub funciona. Está escrito em linguagem simples, como se estivéssemos conversando. Vamos explicar cada parte do projeto de forma didática!

---

## 📋 O que é o ForumHub?

ForumHub é uma **API REST** (uma aplicação que responde a requisições HTTP) para gerenciar tópicos de um fórum. Pense nela como o "backend" de um site tipo Stack Overflow ou um fórum de perguntas e respostas.

### Funcionalidades:
1. ✅ Criar tópicos
2. ✅ Listar tópicos
3. ✅ Ver detalhes de um tópico
4. ✅ Atualizar tópicos
5. ✅ Deletar tópicos
6. ✅ **Autenticação com JWT** (login seguro)

---

## 🏗️ Arquitetura do Projeto

O projeto usa uma **arquitetura em camadas**. É como construir uma casa em andares, onde cada andar tem uma responsabilidade específica:

```
┌─────────────────────────────────────┐
│        Controller Layer             │  ← Recebe requisições HTTP
│   (TopicoController, etc)           │
└─────────────────────────────────────┘
            ↓
┌─────────────────────────────────────┐
│         Service Layer               │  ← Contém a lógica de negócio
│     (TopicoService, etc)            │
└─────────────────────────────────────┘
            ↓
┌─────────────────────────────────────┐
│       Repository Layer              │  ← Acessa o banco de dados
│   (TopicoRepository, etc)           │
└─────────────────────────────────────┘
            ↓
┌─────────────────────────────────────┐
│          Database                   │  ← MySQL
│         (topicos, usuarios)         │
└─────────────────────────────────────┘
```

### Por que usar camadas?

Imagine que você tem um restaurante:
- **Controller** = Garçom (recebe o pedido do cliente)
- **Service** = Cozinha (prepara o pedido, aplica as regras)
- **Repository** = Despensa (busca os ingredientes/dados)
- **Database** = Estoque (onde os ingredientes estão guardados)

Cada um faz seu trabalho, e isso deixa tudo organizado!

---

## 📦 Estrutura de Pacotes

```
com.forumhub/
├── controller/       # Recebe requisições HTTP (endpoints)
├── service/          # Lógica de negócio (regras da aplicação)
├── repository/       # Comunicação com o banco de dados
├── model/            # Entidades (representam tabelas do banco)
├── dto/              # Objetos para transferir dados (Request/Response)
└── security/         # Configurações de segurança e JWT
```

### O que é cada coisa?

**Controller**: É como um atendente. Quando alguém faz uma requisição HTTP (GET, POST, etc), o controller é quem recebe e responde.

**Service**: É o "cérebro" da aplicação. Aqui ficam as regras do negócio, tipo "não permitir tópicos duplicados".

**Repository**: É quem conversa com o banco de dados. Usa JPA (Java Persistence API) para facilitar.

**Model**: São as classes que representam as tabelas do banco. Exemplo: classe `Topico` = tabela `topicos`.

**DTO**: Objetos simples usados para receber dados (Request) ou enviar dados (Response). São como formulários.

**Security**: Configurações de segurança, filtros e geração de tokens JWT.

---

## 🔄 Fluxo de CRUD (Criar, Ler, Atualizar, Deletar)

Vamos ver o que acontece quando você quer **criar um tópico**:

### Passo a passo:

```
1. Cliente faz requisição HTTP POST /topicos
   ↓
2. TopicoController recebe a requisição
   ↓
3. Controller chama TopicoService.criarTopico()
   ↓
4. Service valida os dados e regras de negócio
   ↓
5. Service chama TopicoRepository.save()
   ↓
6. Repository salva no banco de dados MySQL
   ↓
7. Banco retorna o tópico salvo com ID
   ↓
8. Repository retorna para Service
   ↓
9. Service retorna para Controller
   ↓
10. Controller retorna HTTP 201 Created com o tópico
```

### Exemplo prático:

**Requisição:**
```json
POST /topicos
{
  "titulo": "Dúvida sobre Java",
  "mensagem": "Como usar ArrayList?",
  "autor": "João",
  "curso": "Java Básico"
}
```

**Resposta:**
```json
HTTP 201 Created
{
  "id": 1,
  "titulo": "Dúvida sobre Java",
  "mensagem": "Como usar ArrayList?",
  "dataCriacao": "2026-02-20T20:30:00",
  "status": "ABERTO",
  "autor": "João",
  "curso": "Java Básico"
}
```

---

## 🔐 Fluxo de Autenticação com JWT

### O que é JWT?

**JWT** (JSON Web Token) é como um **ingresso de show**:
- Você compra o ingresso no início (faz login)
- Toda vez que quer entrar em algum lugar do show (acessar um endpoint), mostra o ingresso
- O segurança valida o ingresso (servidor valida o token)
- Se o ingresso é válido, você pode passar

### Como funciona no ForumHub?

#### 1️⃣ **FAZER LOGIN** (Obter o Token)

```
Cliente → POST /login {login: "admin", senha: "123456"}
         ↓
AutenticacaoController recebe
         ↓
AuthenticationManager valida login/senha no banco
         ↓
Se correto, TokenService gera um JWT
         ↓
JWT é retornado para o cliente
```

**Exemplo:**
```json
POST /login
{
  "login": "admin",
  "senha": "123456"
}

Resposta:
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

#### 2️⃣ **ACESSAR RECURSOS PROTEGIDOS** (Usar o Token)

```
Cliente → GET /topicos
          Header: Authorization: Bearer [TOKEN]
         ↓
SecurityFilter intercepta a requisição
         ↓
SecurityFilter extrai o token do header
         ↓
TokenService valida o token
         ↓
Se válido, busca o usuário no banco
         ↓
Seta o usuário no contexto do Spring Security
         ↓
Requisição continua normalmente até o Controller
```

**Exemplo:**
```bash
GET /topicos
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

### O que tem dentro do JWT?

Um JWT tem 3 partes separadas por ponto:

```
header.payload.signature
```

**Header**: Tipo do token e algoritmo usado
**Payload**: Dados do usuário (login, data de expiração)
**Signature**: Assinatura digital para garantir que não foi adulterado

---

## 🗄️ Estrutura do Banco de Dados

Temos 2 tabelas principais:

### Tabela: `topicos`

```sql
CREATE TABLE topicos (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    titulo VARCHAR(255) NOT NULL,
    mensagem TEXT NOT NULL,
    data_criacao DATETIME NOT NULL,
    status VARCHAR(50) NOT NULL,
    autor VARCHAR(255) NOT NULL,
    curso VARCHAR(255) NOT NULL
);
```

**Explicação dos campos:**
- `id`: Identificador único do tópico (gerado automaticamente)
- `titulo`: Título do tópico
- `mensagem`: Conteúdo/pergunta do tópico
- `data_criacao`: Quando foi criado (gerado automaticamente)
- `status`: Status do tópico (padrão: "ABERTO")
- `autor`: Nome de quem criou
- `curso`: Curso relacionado ao tópico

### Tabela: `usuarios`

```sql
CREATE TABLE usuarios (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    login VARCHAR(100) UNIQUE NOT NULL,
    senha VARCHAR(255) NOT NULL
);
```

**Explicação dos campos:**
- `id`: Identificador único do usuário
- `login`: Nome de usuário (único)
- `senha`: Senha criptografada com BCrypt

**Usuário de teste:**
- Login: `admin`
- Senha: `123456`

---

## 🛠️ Tecnologias Usadas (e por quê?)

### 1. **Java 17**
**O que é?** Linguagem de programação.  
**Por que?** Linguagem robusta, orientada a objetos, muito usada no mercado.

### 2. **Spring Boot 3**
**O que é?** Framework que facilita criar aplicações Java.  
**Por que?** Tira muito trabalho repetitivo. Ao invés de configurar tudo na mão, o Spring Boot já vem configurado.

### 3. **Spring Data JPA**
**O que é?** Biblioteca para trabalhar com banco de dados.  
**Por que?** Você não precisa escrever SQL! Basta criar uma interface e o Spring gera as queries automaticamente.

Exemplo:
```java
public interface TopicoRepository extends JpaRepository<Topico, Long> {
    // Pronto! Já tem métodos save(), findAll(), findById(), delete()...
}
```

### 4. **Spring Security**
**O que é?** Framework de segurança.  
**Por que?** Protege sua aplicação, gerencia autenticação e autorização de forma profissional.

### 5. **JWT (Auth0 library)**
**O que é?** Biblioteca para criar e validar tokens JWT.  
**Por que?** É o padrão da indústria para autenticação stateless (sem sessão no servidor).

### 6. **MySQL**
**O que é?** Banco de dados relacional.  
**Por que?** Banco confiável, muito usado, fácil de instalar e gerenciar.

### 7. **Flyway**
**O que é?** Ferramenta de versionamento de banco de dados.  
**Por que?** Controla mudanças no banco como se fosse um "Git para SQL". Cada mudança fica registrada numa migration.

### 8. **Lombok**
**O que é?** Biblioteca que gera código automaticamente.  
**Por que?** Ao invés de escrever getters/setters/construtores, você só coloca `@Data` e o Lombok gera tudo.

Exemplo:
```java
@Data  // Gera getters, setters, toString, equals, hashCode
public class Topico {
    private String titulo;
    // Não precisa escrever getTitulo(), setTitulo()...
}
```

### 9. **Maven**
**O que é?** Gerenciador de dependências e build.  
**Por que?** Baixa bibliotecas automaticamente e gerencia o projeto.

### 10. **Bean Validation**
**O que é?** Valida dados automaticamente.  
**Por que?** Ao invés de validar campo por campo na mão, você coloca anotações:

```java
@NotBlank(message = "Título é obrigatório")
private String titulo;
```

---

## 🔍 Como o JWT funciona na prática?

### Geração do Token (TokenService.gerarToken)

```java
public String gerarToken(Usuario usuario) {
    Algorithm algorithm = Algorithm.HMAC256(secret);
    return JWT.create()
            .withIssuer("ForumHub")           // Quem criou o token
            .withSubject(usuario.getLogin())  // Identificador do usuário
            .withExpiresAt(dataExpiracao())   // Quando expira
            .sign(algorithm);                 // Assina com a chave secreta
}
```

**O que está acontecendo?**
1. Cria um algoritmo de assinatura (HMAC256) usando uma chave secreta
2. Cria o JWT com informações do usuário
3. Define quando o token expira (1 hora no nosso caso)
4. Assina o token (criptografa para garantir que não foi adulterado)

### Validação do Token (TokenService.validarToken)

```java
public String validarToken(String token) {
    Algorithm algorithm = Algorithm.HMAC256(secret);
    return JWT.require(algorithm)
            .withIssuer("ForumHub")
            .build()
            .verify(token)       // Verifica se o token é válido
            .getSubject();       // Retorna o login do usuário
}
```

**O que está acontecendo?**
1. Usa a mesma chave secreta para verificar a assinatura
2. Verifica se o token foi criado pelo ForumHub (issuer)
3. Verifica se o token não expirou
4. Se tudo OK, retorna o login do usuário que estava no token

---

## 🔒 Fluxo Completo de Segurança

### Sem Token (Primeira Vez)

```
1. Cliente não tem token
   ↓
2. Faz POST /login com login e senha
   ↓
3. Spring Security valida no banco
   ↓
4. Se correto, gera JWT
   ↓
5. Cliente recebe o token
```

### Com Token (Acessos Seguintes)

```
1. Cliente já tem token
   ↓
2. Envia token no header: Authorization: Bearer [TOKEN]
   ↓
3. SecurityFilter intercepta
   ↓
4. SecurityFilter valida o token
   ↓
5. Se válido, busca usuário e autentica
   ↓
6. Requisição continua normalmente
```

### O que acontece se o Token for inválido?

```
1. Token expirado / inválido / ausente
   ↓
2. Spring Security bloqueia
   ↓
3. Retorna HTTP 403 Forbidden
```

---

## 📝 Principais Classes e Suas Responsabilidades

### Controller
**TopicoController**: Recebe requisições sobre tópicos  
**AutenticacaoController**: Recebe requisições de login

### Service
**TopicoService**: Lógica de negócio dos tópicos  
**TokenService**: Gera e valida JWT  
**AutenticacaoService**: Carrega dados do usuário para autenticação

### Repository
**TopicoRepository**: Acessa tabela topicos  
**UsuarioRepository**: Acessa tabela usuarios

### Model (Entidades)
**Topico**: Representa um tópico no banco  
**Usuario**: Representa um usuário no banco

### DTO
**TopicoRequest**: Dados para criar/atualizar tópico  
**TopicoResponse**: Dados retornados sobre um tópico  
**LoginRequest**: Dados de login  
**TokenResponse**: Token JWT retornado

### Security
**SecurityConfig**: Configurações gerais de segurança  
**SecurityFilter**: Filtro que valida JWT em cada requisição

---

## 🎓 Conceitos Importantes Para Estudar

### 1. **Stateless vs Stateful**

**Stateful** (com sessão):
- Servidor guarda informação de quem está logado
- Problema: difícil escalar (muitos servidores)

**Stateless** (sem sessão - JWT):
- Servidor não guarda nada
- Token tem todas as informações
- Melhor para escalar

### 2. **BCrypt**

É um algoritmo de criptografia **unidirecional**:
- Você consegue criptografar uma senha
- Mas **não consegue descriptografar**
- Para validar, você criptografa de novo e compara

Exemplo:
```
Senha: "123456"
BCrypt: "$2a$10$Y50UaMFOxteibQEYLrwuAe..."

Para validar:
1. Usuário envia "123456"
2. BCrypt criptografa "123456"
3. Compara com o hash do banco
4. Se igual, senha correta!
```

### 3. **HMAC256**

É o algoritmo usado para **assinar** o JWT:
- Usa uma chave secreta
- Garante que o token não foi alterado
- Só quem tem a chave consegue validar

### 4. **Filter Chain**

É uma cadeia de filtros que a requisição passa:
```
Requisição → Filter 1 → Filter 2 → Filter 3 → Controller
```

No nosso caso:
```
Requisição → SecurityFilter → Controller
```

O SecurityFilter valida o JWT antes da requisição chegar no controller.

### 5. **Dependency Injection**

O Spring cria e gerencia objetos (beans) para você:
```java
@Autowired
private TopicoService topicoService;
```

O Spring automaticamente:
1. Cria uma instância de TopicoService
2. Injeta no controller
3. Você não precisa fazer `new TopicoService()`

---

## 🚀 Como Testar a Aplicação

### 1. Fazer Login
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

### 2. Usar o Token para Criar Tópico
```bash
curl -X POST http://localhost:8080/topicos \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer [SEU_TOKEN_AQUI]" \
  -d '{
    "titulo": "Dúvida sobre JWT",
    "mensagem": "Como funciona o JWT?",
    "autor": "Maria",
    "curso": "Spring Security"
  }'
```

### 3. Listar Tópicos (com Token)
```bash
curl http://localhost:8080/topicos \
  -H "Authorization: Bearer [SEU_TOKEN_AQUI]"
```

---

## 🔑 Configurações Importantes

### application.properties

```properties
# Chave secreta usada para assinar o JWT
jwt.secret=minha-chave-secreta-super-segura-para-jwt-forumhub-2026

# Tempo de expiração do token em milissegundos (1 hora = 3600000ms)
jwt.expiration=3600000
```

**⚠️ IMPORTANTE:** Em produção, NUNCA coloque a chave secreta no código! Use variáveis de ambiente.

---

## 📚 Resumo do Fluxo Completo

```
1. Usuário faz login → recebe JWT
2. Usuário guarda o JWT
3. Toda requisição envia: Authorization: Bearer [JWT]
4. SecurityFilter valida o JWT
5. Se válido, requisição continua
6. Controller processa
7. Service aplica regras
8. Repository acessa banco
9. Resposta volta ao usuário
```

---

## 🎯 Próximos Passos Para Estudar

1. ✅ Entenda bem o fluxo de requisição (Controller → Service → Repository)
2. ✅ Estude como o JWT é gerado e validado
3. ✅ Veja como o Spring Security funciona
4. ✅ Experimente criar novos endpoints
5. ✅ Teste com Postman ou Insomnia
6. ✅ Leia sobre REST APIs
7. ✅ Estude JPA e relacionamentos entre tabelas

---

## 💡 Dicas de Estudo

- **Leia o código com calma**: Não tenha pressa, entenda cada linha
- **Faça experimentos**: Mude valores, adicione logs, quebre o código de propósito para ver o que acontece
- **Use debugger**: Coloque breakpoints e veja o que está acontecendo em cada passo
- **Leia a documentação**: Spring Boot, Spring Security, JWT
- **Crie seu próprio projeto**: A melhor forma de aprender é fazendo!

---

## 📖 Glossário (Palavras que você precisa conhecer)

**API**: Interface de Programação de Aplicações (forma de um sistema conversar com outro)  
**REST**: Estilo de arquitetura para APIs (usa HTTP: GET, POST, PUT, DELETE)  
**JWT**: Token de autenticação em formato JSON  
**Stateless**: Sem estado (servidor não guarda informação da sessão)  
**Bean**: Objeto gerenciado pelo Spring  
**Dependency Injection**: Spring cria e injeta objetos automaticamente  
**DTO**: Objeto de Transferência de Dados  
**Entity**: Classe que representa uma tabela do banco  
**Repository**: Interface que acessa o banco de dados  
**Migration**: Script de alteração do banco de dados  
**CRUD**: Create, Read, Update, Delete (operações básicas)  
**BCrypt**: Algoritmo de criptografia de senha  
**HMAC256**: Algoritmo de assinatura digital  

---

## ✅ Checklist de Conhecimentos

Use este checklist para verificar se você entendeu tudo:

- [ ] Sei o que é uma API REST
- [ ] Entendo a estrutura de camadas (Controller, Service, Repository)
- [ ] Sei o que é JWT e para que serve
- [ ] Entendo como funciona o login
- [ ] Sei como o token é validado
- [ ] Entendo o papel do SecurityFilter
- [ ] Sei como usar @Autowired
- [ ] Entendo o que são DTOs
- [ ] Sei a diferença entre Entity e DTO
- [ ] Entendo como o JPA funciona
- [ ] Sei o que é BCrypt
- [ ] Entendo o fluxo completo de uma requisição

---

**Lembre-se:** Programação se aprende praticando! Não desanime se não entender tudo de primeira. Continue estudando, testando e experimentando. Você vai longe! 🚀

**Dúvidas?** Releia este documento quantas vezes precisar. Cada leitura você vai entender mais coisas!

Bons estudos! 📚✨

