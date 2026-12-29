# Guia de Contexto para Agentes e LLMs — Kuasys

Este diretório concentra a documentação operacional voltada a LLMs e agentes de desenvolvimento que trabalham no repositório **Kuasys**.

---

## 1. Resumo da Stack e Arquitetura

- **Linguagem / Runtime**: Java 25 (`maven.compiler.release=25`)
- **Framework**: Quarkus `3.34.1` (`quarkus-rest`, `quarkus-rest-jackson`, `quarkus-hibernate-orm-panache`, `quarkus-hibernate-validator`)
- **Banco de Dados**: PostgreSQL (via Docker Compose em dev; porta `5432` para app, `5433` para Keycloak)
- **Identidade e Segurança**: Keycloak (`kuasys-realm`, porta `8080`) + `quarkus-oidc` + `quarkus-keycloak-admin-rest-client`
- **Mapeamento DTO ↔ Entidade**: MapStruct `1.6.3` (**sem Lombok** — todas as entidades/enums usam getters, setters e construtores explícitos; DTOs são Java `record`)
- **Porta HTTP da API**: `8081` (`quarkus.http.port=8081`)

### Organização dos Pacotes (`src/main/java/br/unitins/`)
- `resource/` — Endpoints Jakarta REST (9 Resources)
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

Antes de alterar áreas sensíveis, considere os problemas já catalogados em [`docs/diagnostico-arquitetural.md`](../docs/diagnostico-arquitetural.md) e [`docs/seguranca.md`](../docs/seguranca.md):
- `src/main/resources/META-INF/resources/private.pem` e `public.pem` ainda existem e ficam expostos via HTTP estático (item prioritário `SEC-01`).
- `UsuarioRepository.findByLogin` referencia um atributo `login` inexistente em `Usuario` (`BUG-01`).
- `UsuarioServiceImpl.create` ainda não integra com `KeycloakService` nem preenche `keycloakId` (`BUG-02`).
- `StatusPedidoConverter` não possui `@Converter` (`BUG-05`).
- `PedidoServiceImpl.createPedido` ainda não valida/baixa `Edicao.estoque` nem bloqueia `quantidade <= 0` (`BUG-03`).
- `QuadrinistaResource.alterar` (`PUT /quadrinistas/{id}`) é um stub que retorna `200 OK` sem persistir nada (`BUG-04`).
- `classDiagram.plantuml` na raiz está desatualizado em relação às entidades reais (ver seção 4 de `docs/diagnostico-arquitetural.md`).
