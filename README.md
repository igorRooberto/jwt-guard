<div align="center">

# 🔐 JWT Guard

<p align="center">
  <img src="https://img.shields.io/badge/Java-21-orange" />
  <img src="https://img.shields.io/badge/Spring_Boot-4.x-6DB33F" />
  <img src="https://img.shields.io/badge/Spring_Security-6DB33F" />
  <img src="https://img.shields.io/badge/Maven-Build-C71A36" />
  <img src="https://img.shields.io/badge/Status-Em_Desenvolvimento-orange" />
</p>

</div>

## Sobre o JWT Guard

**JWT Guard** é uma API REST desenvolvida com Java 21, Spring Boot e Spring Security para implementar autenticação e autorização *stateless* de forma segura, modular e reutilizável. O projeto foi pensado para centralizar o controle de acesso baseado em tokens e hierarquia de permissões, oferecendo recursos essenciais como:

* **Autenticação *stateless* com par de tokens** (*Access Token* de curta duração e *Refresh Token* com chaves secretas independentes).
* **Filtro de segurança customizado** (`OncePerRequestFilter`) para validação criptográfica e injeção de contexto do usuário.
* **Controle de acesso baseado em papéis (RBAC)** com suporte nativo a **hierarquia de *roles*** (`RoleHierarchy`).
* **Criptografia segura de senhas** utilizando `BCryptPasswordEncoder`.
* **Tratamento global e padronizado de exceções** (`401 Unauthorized` e `403 Forbidden`) integrado ao ciclo de filtros do Spring Security.
* **Configuração externalizada via variáveis de ambiente** com suporte a template `.env.example`.

**JWT Guard** é estruturado, confiável e oferece uma base sólida para proteger aplicações modernas e servir como módulo de segurança reutilizável em APIs REST.

## Tecnologias

## Como Executar

## Endpoints

## Exemplos de uso

## Decisões Técnicas

## Licença
Este projeto está sob a licença [MIT](LICENSE).
