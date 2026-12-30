<div align="center">

# 🔐 JWT Guard

<p align="center">
  <img src="https://img.shields.io/badge/Java-21-orange" />
  <img src="https://img.shields.io/badge/Spring_Boot-3.x-6DB33F" />
  <img src="https://img.shields.io/badge/Spring_Security-6DB33F" />
  <img src="https://img.shields.io/badge/Maven-Build-C71A36" />
  <img src="https://img.shields.io/badge/Status-Em_Desenvolvimento-orange" />
</p>

</div>

## Sobre o JWT Guard

**JWT Guard** é uma API REST desenvolvida com Java 21, Spring Boot e Spring Security para implementar autenticação e autorização *stateless* de forma segura, modular e reutilizável. O projeto foi pensado para centralizar o controle de acesso baseado em tokens e hierarquia de permissões, oferecendo recursos essenciais como:

* **Autenticação *stateless* com par de tokens** (*Access Token* de curta duração e *Refresh Token* com chaves secretas independentes).
* **Filtro de segurança customizado** (`OncePerRequestFilter`) para validação criptográfica e injeção de contexto do usuário.
* **Controle de acesso baseado em papéis (RBAC)** com suporte nativo a **hierarquia de *roles*** (`RoleHierarchy`) e segurança em nível de método (`@PreAuthorize`).
* **Criptografia segura de senhas** utilizando `BCryptPasswordEncoder`.
* **Tratamento global e padronizado de exceções** (`401 Unauthorized` e `403 Forbidden`) integrado ao ciclo de filtros do Spring Security.
* **Configuração externalizada via variáveis de ambiente** com suporte a template `.env.example`.

**JWT Guard** é estruturado, confiável e oferece uma base sólida para proteger aplicações modernas e servir como módulo de segurança reutilizável em APIs REST.

## Tecnologias utilizadas

| Área | Tecnologias |
|---|---|
| Linguagem e framework | Java 21, Spring Boot 4 |
| Segurança | Spring Security, java-jwt, BCrypt |
| Persistência | PostgreSQL, Spring Data JPA, Flyway |
| Documentação | OpenAPI, Swagger UI |
| Infraestrutura | Docker, Docker Compose, Maven |

## Como executar

Pré-requisito: Docker instalado e em execução.

```bash
git clone https://github.com/igorRooberto/jwt-guard.git
cd jwt-guard
cp .env.example .env   # preencha as chaves e a senha
docker compose up --build
```

- API: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui/index.html

## Endpoints

| Método | Rota | Descrição | Sucesso | Erros |
|---|---|---|---|---|
| POST | `/api/v1/auth/register` | Cadastra um usuário | 201 | 400, 409 |
| POST | `/api/v1/auth/login` | Autentica e retorna os tokens | 200 | 400, 401 |
| POST | `/api/v1/auth/refresh-token` | Gera um novo par de tokens | 200 | 400, 401 |

## Decisões técnicas

### Por que UseCases?
Separei cada ação (cadastrar, logar e renovar o token) em um UseCase próprio, em vez de juntar tudo em um único service. Assim cada classe tem uma responsabilidade, o controller só recebe a requisição e devolve a resposta, e consigo testar cada regra isoladamente.

### Por que JWT com access e refresh token?
Usei JWT para não precisar guardar sessão no servidor. O access token dura pouco, o que reduz o estrago se ele vazar, e o refresh token me permite renová-lo sem pedir a senha de novo. Assinei cada um com uma chave diferente para que um não seja aceito no lugar do outro.

### Por que BCrypt?
Não quero senha em texto puro no banco. O BCrypt gera um hash com salt e é lento de propósito, o que dificulta ataques de força bruta.

### Por que PostgreSQL e Flyway?
Escolhi o PostgreSQL por ser um banco relacional robusto e gratuito. Com o Flyway, versiono as mudanças do banco junto com o código.

### Por que Docker multistage?
Quis que qualquer pessoa rodasse o projeto sem instalar Java ou Postgres. No multistage, a imagem final leva só o JRE e o `.jar`.

### Por que o OpenAPI em YAML?
Preferi não encher os controllers de anotações. A documentação fica separada e o código, mais limpo.

