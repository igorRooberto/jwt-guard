<div align="center">

# 🔐 JWT Guard

<p align="center">
  <img src="https://img.shields.io/badge/Java-21-orange" />
  <img src="https://img.shields.io/badge/Spring_Boot-4.x-6DB33F" />
  <img src="https://img.shields.io/badge/Spring_Security-6DB33F" />
  <img src="https://img.shields.io/badge/Maven-Build-C71A36" />
  <img src="https://img.shields.io/badge/Status-Evolução_Contínua-blue" />
</p>

</div>

## 📖 Sobre o JWT Guard
 
**O que faz:** é uma API REST de autenticação e autorização. Ela cadastra usuários, faz login, gera e renova tokens e controla o acesso de acordo com o papel de cada usuário.
 
**Com o que foi construído:** Java 21, Spring Boot 4, Spring Security, JWT, PostgreSQL, Flyway e Docker.
 
**Por quê:** o objetivo é oferecer uma base de segurança reaproveitável em outros projetos, um projeto técnico, aplicando autenticação sem sessão, controle de acesso por papéis e boas práticas de organização de código.

 ---
 
## 🧠 Decisões Técnicas
 
### 🧩 Por que casos de uso?
A escolha segue o **Princípio da Responsabilidade Única**: cada ação (cadastro, login e renovação do token) possui seu próprio caso de uso, com um único motivo para mudar. Isso evita um serviço com várias regras acumuladas, mantém o controlador restrito à requisição e à resposta e permite testar cada caso separadamente.
 
### 🔑 Por que JWT com access e refresh token?
O JWT dispensa o armazenamento de sessão no servidor. A curta duração do access token reduz o impacto de um eventual vazamento, e o refresh token permite renová-lo sem solicitar a senha novamente. Cada tipo é assinado com uma chave própria, para que um não seja aceito no lugar do outro.
 
### 🔒 Por que BCrypt?
As senhas não são armazenadas em texto puro. O BCrypt gera um hash com salt e é propositalmente lento, o que dificulta ataques de força bruta.
 
### 🗄️ Por que PostgreSQL e Flyway?
O PostgreSQL é um banco relacional robusto e gratuito. Com o Flyway, as mudanças no esquema são versionadas junto ao código.
 
### 🐳 Por que Docker multistage?
A aplicação pode ser executada sem a instalação local de Java ou PostgreSQL. No build em múltiplos estágios, a imagem final contém apenas o JRE e o `.jar`.
 
### 📑 Por que o OpenAPI em YAML?
A documentação fica separada dos controladores, o que mantém o código livre de excesso de anotações.
 
---
 
## 🛠️ Tecnologias
 
| Área | Tecnologias |
|---|---|
| Linguagem e framework | Java 21, Spring Boot 4 |
| Segurança | Spring Security, java-jwt (Auth0), BCrypt |
| Persistência | PostgreSQL, Spring Data JPA, Flyway |
| Documentação | OpenAPI, Swagger UI |
| Infraestrutura | Docker, Docker Compose, Maven |
 
---
 
## 🚀 Como Executar
 
> [!IMPORTANTE]
> É necessário ter o Docker instalado e em execução.
 
```bash
git clone https://github.com/igorRooberto/jwt-guard.git
cd jwt-guard
cp .env.example .env   # preencha as chaves e a senha
docker compose up --build
```
 
- API: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui/index.html
 
---
 
## 🔗 Endpoints
 
| Método | Rota | Descrição | Sucesso | Erros |
|---|---|---|---|---|
| POST | `/api/v1/auth/register` | Cadastra um usuário | 201 | 400, 409 |
| POST | `/api/v1/auth/login` | Autentica e retorna os tokens | 200 | 400, 401 |
| POST | `/api/v1/auth/refresh-token` | Gera um novo par de tokens | 200 | 400, 401 |
 
---
 
## 📬 Exemplos de uso
 
> [!NOTE]
> URL base: `http://localhost:8080`
 
### 👤 Cadastro
 
`POST /api/v1/auth/register`
 
```json
{
  "name": "Igor Ribeiro",
  "email": "igor@example.com",
  "password": "StrongP@ss123"
}
```
 
Resposta: `201 Created`, sem corpo, com o cabeçalho `Location: http://localhost:8080/api/v1/users/1`.
 
### 🔓 Login
 
`POST /api/v1/auth/login`
 
```json
{
  "email": "igor@example.com",
  "password": "StrongP@ss123"
}
```
 
Resposta: `200 OK`
 
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```
 
### 🔄 Renovação dos tokens
 
`POST /api/v1/auth/refresh-token`
 
```json
{
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```
 
Resposta: `200 OK`
 
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```
 
---
 
## 📄 Licença
 
Este projeto está sob a licença [MIT](LICENSE).
