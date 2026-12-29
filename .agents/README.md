# Guia de Contexto para Agentes e LLMs — Kuasys

Este diretório concentra a documentação operacional voltada a LLMs e agentes de desenvolvimento que trabalham no repositório **Kuasys**.

---

## 1. Resumo da Stack e Arquitetura

- **Linguagem / Runtime**: Java 25 (`maven.compiler.release=25`)
- **Framework**: Quarkus `3.34.1` (`quarkus-rest`, `quarkus-rest-jackson`, `quarkus-hibernate-orm-panache`, `quarkus-hibernate-validator`)
- **Banco de Dados e Cache**: PostgreSQL (portas `5432` app / `5433` Keycloak) e **Redis 7** (porta `6379`, carrinho de compras persistente) via Docker Compose
- **Identidade e Segurança**: Keycloak (`kuasys-realm`, porta `8080`) + `quarkus-oidc` + `quarkus-keycloak-admin-rest-client`
- **Mapeamento DTO ↔ Entidade**: MapStruct `1.6.3` (**sem Lombok** — todas as entidades/enums usam getters, setters e construtores explícitos; DTOs são Java `record`)
- **Porta HTTP da API**: `8081` (`quarkus.http.port=8081`)

### Organização dos Pacotes (`src/main/java/br/unitins/`)
- `resource/` — Endpoints Jakarta REST (10 Resources ativos: catálogo + `Credito`, `Usuario`, `Endereco`, `Pedido` e `Carrinho`)
- `service/` e `service/interfaces/` — Regras de negócio e orquestração transacional
- `repository/` — Repositórios Panache (`PanacheRepository`)
- `model/` e `model/enums/` — Entidades JPA (herdam de `BaseEntity`) e enums de domínio
- `converter/` — `AttributeConverter`s JPA
- `dto/` — Java `record`s de entrada e saída
- `mapper/` — Interfaces MapStruct (`JAKARTA_CDI`)
- `security/` — `Roles` (`admin`, `user`) e `CurrentUserService` (extração de `sub` do JWT e checagem de ownership)
- `exceptions/` — `ValidationException`, `ProblemDetail` e `ValidationExceptionMapper`

---

## 2. Convenções Obrigatórias para Qualquer Alteração

1. **Não reintroduzir Lombok**: o projeto migrou para código Java explícito (sem `org.projectlombok:lombok` nem `lombok-mapstruct-binding`).
2. **Segurança *fail-closed***: `quarkus.security.jaxrs.deny-unannotated-endpoints=true` está ativo. Todo endpoint REST deve declarar explicitamente `@PermitAll` ou `@RolesAllowed(...)` **no nível do método** (nunca `@PermitAll` na classe), importando de `jakarta.annotation.security.*` e usando constantes de `br.unitins.security.Roles` (`Roles.ADMIN`, `Roles.USER`).
3. **Anti-IDOR / Ownership**: nunca confiar em `usuarioId` enviado pelo cliente em operações de conta/compra. Usar `CurrentUserService` (`getUsuarioAutenticado()`, `assertOwnerOrAdmin(...)`, `assertOwnerOrAdminByUsuarioId(...)`).
4. **Testes sem infraestrutura externa**: `./mvnw test` usa `src/test/resources/application.properties` (`datasource.active=false`, `hibernate-orm.active=false`, `oidc.enabled=false`), `@TestSecurity` (`quarkus-test-security`) e `@InjectMock` (`quarkus-junit-mockito`). Sempre rodar `./mvnw test` após mudanças de código.

---

## 3. Mapa da Documentação do Projeto

### Documentação de Produto e Engenharia (`docs/`)
- [Regras de Negócio](../docs/regras-de-negocio.md) — Entidades, relacionamentos, regras implementadas e decisões em aberto.
- [Diagnóstico Arquitetural](../docs/diagnostico-arquitetural.md) — Bugs latentes, inconsistências de DTO/API, problemas estruturais e divergências do `classDiagram.plantuml`.
- [Segurança](../docs/seguranca.md) — Controles atuais + auditoria de vulnerabilidades (incluindo `SEC-01` a `SEC-10`).
- [Roadmap de Evolução](../docs/roadmap-evolucao.md) — Plano priorizado por fases (integra o antigo `TODO_REFACTOR.md`).

### Documentação Operacional para Agentes (`.agents/`)
- [Configuração Keycloak e Segurança](KEYCLOAK_SECURITY_CONFIG.md) — Detalhes de configuração do realm, roles, fluxo OIDC/JWT e comandos cURL de teste.

---

## 4. Armadilhas Conhecidas (Não Introduzir Regressões)

Antes de alterar áreas sensíveis, considere os próximos passos no [`docs/roadmap-evolucao.md`](../docs/roadmap-evolucao.md):
- **Fase 3**: paginação/filtros em listagens `GET`, mitigação de N+1 (`@EntityGraph`/projeções), migração de schema com Flyway/Liquibase e refinamento de domínio rico.
- **Fase 4 / Backlog**: testes de repositório/mappers, observabilidade, CORS/rate limiting, BFF (`application-type=hybrid`), soft delete global (`BaseEntity.ativo`) e mídia S3 (SeaweedFS + WebP).
