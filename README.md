# Kuasys

API REST de um e-commerce especializado em quadrinhos (HQs), desenvolvida com **Java 25**, **Quarkus**, **PostgreSQL** e **Keycloak**.

## Sobre a API

O Kuasys fornece os recursos necessários para operar uma loja virtual de quadrinhos:

- **Catálogo Editorial**: consulta pública e gestão administrativa de quadrinhos, edições, coleções, editoras, quadrinistas e imagens de capa.
- **Usuários e Endereços**: cadastro e consulta de perfil autenticado, além do gerenciamento de endereços de entrega protegidos por proprietário.
- **Pedidos**: criação e acompanhamento de pedidos vinculados ao usuário autenticado, com cálculo automático de valores.
- **Autenticação e Autorização**: controle de acesso via tokens JWT emitidos pelo Keycloak, com perfis de cliente (`user`) e administrador (`admin`).

## Como executar

1. Configure as variáveis de ambiente a partir de `.env.example`:
   ```bash
   cp .env.example .env
   ```
2. Suba o PostgreSQL e o Keycloak com Docker Compose:
   ```bash
   docker compose up -d
   ```
3. Inicie a API em modo de desenvolvimento:
   ```bash
   ./mvnw quarkus:dev
   ```
   A API ficará disponível em `http://localhost:8081` e a documentação interativa (Swagger UI) em `http://localhost:8081/q/swagger-ui`.

4. Para executar os testes automatizados:
   ```bash
   ./mvnw test
   ```
