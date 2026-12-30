# Roadmap de Evolução — Kuasys

> **Objetivo**: consolidar em fases priorizadas a evolução técnica e de produto do **Kuasys**, integrando os achados do [Diagnóstico Arquitetural](diagnostico-arquitetural.md), da [Auditoria de Segurança](seguranca.md), das [Regras de Negócio](regras-de-negocio.md) e todos os itens originalmente listados em `TODO_REFACTOR.md`.

---

## Concluído Recentemente

- [x] **Migração para remover o Lombok** *(migrado do antigo `TODO_REFACTOR.md`)* — todas as 12 entidades, 4 enums e `pom.xml` migrados para Java explícito.
- [x] **Padronização de Roles (RBAC) e política *fail-closed*** — constantes `Roles` (`admin`/`user`), anotações explícitas em todos os Resources e `quarkus.security.jaxrs.deny-unannotated-endpoints=true`.
- [x] **Validação de propriedade (*ownership* / anti-IDOR) e rotas `/me`** — `CurrentUserService`, remoção de `usuarioId` em `PedidoCreateDTO`, `GET /usuarios/me`, `GET /enderecos/me`, `GET /pedidos/me`, `GET /pedidos` e `GET /pedidos/{id}`.
- [x] **Suíte inicial de testes de segurança e ownership** — 44 testes automatizados (`EndpointSecurityTest`, `OwnershipEndpointTest`, `CurrentUserServiceTest`, `EnderecoServiceOwnershipTest`, `PedidoServiceTest`, `QuadrinhoServiceTest`).

---

## Fase 0 — Hardening Imediato de Segurança *(Concluída)*

- [x] **SEC-01**: Remover `src/main/resources/META-INF/resources/private.pem` e `public.pem` (expostos via HTTP estático e versionados no Git).
- [x] **SEC-02**: Client/realm antigo substituído por novo client confidencial (segredo antigo no histórico Git não possui mais validade operacional).
- [x] **SEC-04**: Remover dependências de segurança redundantes/mortas no `pom.xml` (`jbcrypt`, `quarkus-smallrye-jwt`, `quarkus-smallrye-jwt-build`, `quarkus-keycloak-authorization`).
- [x] **SEC-06**: Alinhar `quarkus.keycloak.admin-client.client-id=kuasys-backend-client` para unificar OIDC e Admin Client em **1 único client confidencial** com `${KEYCLOAK_CLIENT_SECRET}` (e atualizar `.env.example`).
- [x] **SEC-05**: Atualizar `openapi.yaml` para Authorization Code + PKCE e remover o cadeado global em rotas `@PermitAll`.
- [x] **SEC-08**: Desativar/remover `ImagemResource` da API (eliminando leitura direta do filesystem local), postergando o serviço de mídia para fase futura com SeaweedFS (S3) + WebP.
- [x] **SEC-10**: Restringir `quarkus.hibernate-orm.log.sql=true` ao perfil `%dev`.

---

## Fase 1A — Correção de Bugs Latentes, Validação e Tratamento Global de Erros *(Concluída)*

### Correções de Bugs Latentes
- [x] **BUG-01**: Remover `GET /usuarios/login/{login}`, `UsuarioService.findByLogin` e `UsuarioRepository.findByLogin` (o login no Keycloak já é o `email`, coberto por `GET /usuarios/email/{email}`).
- [x] **BUG-02 / BUG-07**: Integrar `UsuarioServiceImpl.create` e `delete` com `KeycloakService` (criação transacional com rollback compensatório no Keycloak + sincronização de exclusão).
- [x] **BUG-04**: Implementar `QuadrinistaService.update` e `PUT /quadrinistas/{id}`.
- [x] **BUG-05**: Adicionar `@Converter(autoApply = true)` em `StatusPedidoConverter` e corrigir a definição de coluna em `Pedido.statusPedido`.
- [x] **BUG-06**: Validar IDs de associações em `EdicaoServiceImpl.create`/`update` e incluir atualização de `estoque` no `update`.
- [x] **BUG-08**: Tratar `null` em `findById`, `update` e `delete` de todos os services (retornando `404 Not Found` em vez de `200` vazio ou `500` NPE), incluindo validação e associação de `Editora` em `ColecaoServiceImpl.create`.

### Validação e Tratamento de Erros *(integra `TODO_REFACTOR.md`)*
- [x] Aplicar **Bean Validation** (`@NotBlank`, `@NotNull`, `@Positive`, `@PositiveOrZero`, `@Email`, `@Size`, `@PastOrPresent`, `@Pattern`, `@NotEmpty`) em todos os DTOs de entrada e adicionar `@Valid` em `UsuarioResource`, `QuadrinistaResource` e `PedidoResource`.
- [x] Implementar validação de **CPF** (`@CPF`), **CNPJ** (`@CNPJ`), **CEP** (`@Cep`) e **ISBN** (`@Isbn`).
- [x] Criar `ExceptionMapper`s globais padronizados em `ProblemDetail` (RFC 7807) para `ConstraintViolationException` (`400`), `NotFoundException` (`404`), `ForbiddenException` (`403`), `ConflictException` (`409`) e `PersistenceException` (violação de unicidade/FK -> `409 Conflict`).

---

## Fase 1B — Alinhamento de Contratos DTO / API e Limpeza *(Concluída)*

- [x] Desativar/remover temporariamente o campo `nomeImagem` (`Produto`, `EdicaoCreateDTO`) — será substituído futuramente por um ID/chave de objeto retornado pelo **SeaweedFS (S3)** na Fase 4.
- [x] Padronizar `EdicaoResponseDTO` (incluir `estoque`, remover duplicidade `tipoCapaId`/`tipoCapa`) e alinhar `nomeEdicao` -> `nome`.
- [x] Padronizar `PedidoResponseDTO` (`usuarioId` como `Long`, enum tipado `StatusPedido` e lista `itens` via `ItemPedidoResponseDTO`).
- [x] Remover `ColecaoUpdateDTO`, incluir `editora`/`completa` em `ColecaoResponseDTO` (com validação de `dataFimPublicacao >= dataInicioPublicacao`) e expor `principal` em `EnderecoResponseDTO`.
- [x] Limpar código morto/comentado (`UsuarioServiceImpl.update`, `PedidoService.finalizarCompra`).

---

## Fase 2A — Estoque, `@Version`, Ciclo de Vida do Pedido e Endereços Completos *(Concluída)*

- [x] **Concorrência Otimista (`RN-GER-02`)**:
  - [x] Adicionar `@Version` em `BaseEntity` *(do `TODO_REFACTOR.md`)* e mapear `OptimisticLockException` para `409 Conflict` em `PersistenceExceptionMapper`.
- [x] **Estoque, Endereço e Ciclo de Vida do Pedido (`RN-PED-06` a `RN-PED-09`)**:
  - [x] Validar `quantidade > 0`, disponibilidade e baixar `Edicao.estoque` atomicamente no `POST /pedidos` (`Produto.baixarEstoque`), com estorno automático ao cancelar (`Produto.estornarEstoque`).
  - [x] Implementar job agendado (`quarkus-scheduler` + `PedidoExpiracaoScheduler`) para cancelar automaticamente pedidos em `PENDENTE`/`AGUARDANDO_PAGAMENTO` há mais de **24 horas**, estornando o estoque.
  - [x] Exigir `enderecoId` próprio no `POST /pedidos` e gravar **snapshot imutável** (`@Embeddable EnderecoEntrega`) no `Pedido`.
  - [x] Implementar máquina de estados de `StatusPedido` (`PATCH /pedidos/{id}/status` admin e `PATCH /pedidos/{id}/cancelar` user/admin).
  - [x] Expor itens e snapshot de entrega (`EnderecoEntregaDTO`) no `PedidoResponseDTO`.
- [x] **Gestão Completa de Endereços (`RN-END-05`, `RN-END-06`)**:
  - [x] Implementar troca de endereço principal (`PATCH /enderecos/{id}/principal`) garantindo exatamente 1 principal por usuário.
  - [x] Implementar `DELETE /enderecos/{id}` (com ownership e reeleição automática de principal).

---

## Fase 2B — Carrinho de Compras Persistente e Multi-dispositivo no Redis *(Concluída)*

- [x] Adicionar serviço `redis` (com persistência AOF/RDB e volume dedicado) no `docker-compose.yml` e dependência `quarkus-redis-client` no `pom.xml`.
- [x] Implementar armazenamento do carrinho no Redis indexado pelo usuário autenticado (`carrinho:{keycloakId}`) com **TTL de 30 dias** (renovado a cada interação), guardando `edicaoId` + `quantidade` e resolvendo preço/estoque vigentes no PostgreSQL.
- [x] Substituir o `CarrinhoRepository` JPA comentado pela implementação Redis, expor `/carrinho` (`user`/`admin`) e integrar checkout com `Pedido` (limpando a chave Redis após confirmação da transação e removendo `Pedido.tokenSessao`).

---

## Fase 2C — Catálogo Completo e Atualização do Diagrama *(Concluída)*

- [x] Concluir o módulo de **Créditos** (`FuncaoCredito`: `ROTEIRISTA`, `DESENHISTA`, `ARTE_FINALISTA`, `COLORISTA`, `LETRISTA`, `CAPISTA`, `TRADUTOR`; `FuncaoCreditoConverter`, `CreditoMapper`, `CreditoServiceImpl`, `CreditoResource` com `admin`/`@PermitAll` e atualização do `import.sql`).
- [x] Validar regra `Edicao` × `Colecao` × `Editora` (`colecao` opcional para *one-shots*; se informada, `edicao.editora == colecao.editora`).
- [x] Atualizar `classDiagram.plantuml` para refletir o modelo consolidado. *(Mídia com SeaweedFS/WebP, Wishlist, pagamento real, frete e autoedição `PUT /usuarios/me` permanecem no backlog futuro.)*

---

## Fase 3A — Domínio Rico, Encapsulamento e Enums Seguros *(Concluída)*

- [x] Reduzir setters públicos nas entidades (`Produto`, `Edicao`, `Pedido`, `ItemPedido`, `Colecao`, `Credito`, `Editora`, `Quadrinho`, `Quadrinista`, `Endereco`, `Usuario`), mantendo construtores sem argumentos `protected` (JPA) e helpers bidirecionais package-private.
- [x] Criar construtores ricos validando invariantes obrigatórias (incluindo `RN-CAT-07` em `Edicao` e período de publicação em `Colecao`).
- [x] Transformar `Produto` em modelo mais imutável com métodos semânticos (`alterarDadosBasicos`, `alterarPreco`, `ajustarEstoque`, `baixarEstoque`, `estornarEstoque`).
- [x] Fortalecer o agregado `Pedido` / `ItemPedido` (remoção de `setStatusPedido`/`setValorTotal` públicos, `Pedido.adicionarItem(Produto, int)` validando status `PENDENTE` e recalculando `valorTotal` automaticamente).
- [x] Evoluir `valueOf(Long id)` nos 5 enums (`GeneroQuadrinho`, `TipoCapa`, `StatusPedido`, `Perfil`, `FuncaoCredito`) para lançar `ValidationException` em códigos inválidos.

---

## Fase 3B — Performance: Paginação, Ordenação, Filtros, `FetchType` e Eliminação de N+1 *(Concluída)*

- [x] Adicionar **paginação, ordenação (com whitelist) e filtros** (`PageResponseDTO<T>`, `PageRequest`, `PageResult<T>`) em todos os endpoints `GET` de listagem dos 9 módulos.
- [x] Revisar `FetchType` em todos os relacionamentos (`Pedido.usuario` e `Colecao.editora` corrigidos de `EAGER` implícito para `FetchType.LAZY` + `optional = false`, e `LAZY` explícito em `Quadrinho`/`Colecao`/`Edicao`/`Credito`/`Endereco`).
- [x] Eliminar consultas **N+1** com `JOIN FETCH` (`Edicao`, `Credito`, `Endereco`, `findById*` e `PedidoRepository.findExpiradosAntesDe`) e paginação em 2 etapas (IDs paginados + `JOIN FETCH ... WHERE id IN :ids`) para coleções `@OneToMany` (`Colecao.edicoes` e `Pedido.itens -> produto`).

---

## Fase 3C — Migrations Versionadas (Flyway) e Limpeza do Seed de Desenvolvimento *(Concluída)*

- [x] Adotar **Flyway (`quarkus-flyway`)** com `V1__create_initial_schema.sql` (todas as 10 tabelas, constraints únicas, FKs, `version` e índices de performance), substituindo `drop-and-create`/`update` por `hibernate-orm.schema-management.strategy=validate` em todos os perfis.
- [x] Substituir `import.sql` legado por seed limpo exclusivo de `%dev` (`db/dev-seed/V2__dev_seed.sql`) com dados válidos (CPFs, CNPJs, CEPs, ISBN-13 e aderência à regra `RN-CAT-07`), validado por `MigrationResourcesTest`.

---

## Fase 4A — Cobertura Completa de Testes *(Concluída)*

- [x] Testes dos helpers `add`/`remove` das entidades (`EntityRelationshipsTest`: `Usuario`, `Colecao`, `Editora`, `Quadrinho`, `Pedido`).
- [x] Testes dos 4 `AttributeConverter`s + `EnumMapper` (`ConvertersAndEnumMapperTest`) e dos 9 mappers MapStruct (`MappersTest`).
- [x] Testes unitários dos últimos services sem suíte dedicada (`EditoraServiceTest` e `KeycloakServiceTest`) — total de **116 testes passando** em 22 suítes.

---

## Fase 4B — Segurança de Borda, Observabilidade e Auditoria Básica *(Concluída)*

- [x] Configurar CORS por perfil (`${CORS_ORIGINS}`, `allow-credentials=true`), `quarkus.oidc.tls.verification=required` fora de `%dev`, headers de segurança HTTP (`SecurityHeadersFilter` com HSTS em `%prod`) e rate limiting em `POST /usuarios` (`@RateLimited`, `RateLimiterService`, `RateLimitFilter` -> `429 Too Many Requests` em `ProblemDetail` + `Retry-After`).
- [x] Adicionar Health Checks (`quarkus-smallrye-health` + `KuasysLivenessCheck` em `/q/health`), métricas (`quarkus-micrometer` + Prometheus em `/q/metrics` + contadores de pedidos em `PedidoServiceImpl`) e Correlation ID (`CorrelationIdFilter` com `X-Correlation-Id` e `MDC` `[corrId=...]`).
- [x] Implementar auditoria básica (`criadoPor` / `atualizadoPor` em `BaseEntity` via `AuditEntityListener` + `CurrentUserService.getCurrentActor()`), migration `V2__add_audit_columns.sql` e renomeação do seed `%dev` para `V999__dev_seed.sql` — total de **121 testes passando** em 24 suítes.

---

## Backlog Futuro (Fase 4C+ — Produto e Infraestrutura Específica)

- [ ] Testes dos repositories com PostgreSQL real (DevServices / Testcontainers em perfil Maven dedicado `-Pit`).
- [ ] **Soft Delete Global em todos os CRUDs (`RN-GER-01`, `RN-USR-07`)** *(backlog futuro)*: adicionar `ativo` (padrão `true`) em `BaseEntity`, migrar todos os `DELETE` para inativação lógica (`ativo = false`), filtrar registros ativos nas consultas padrão, desabilitar conta no Keycloak ao inativar `Usuario` e definir política de consulta/reativação de inativos pelo `admin`.
- [ ] Evoluir `quarkus.oidc.application-type` para **`hybrid`** (arquitetura **BFF — Backend-for-Frontend** com cookie `HttpOnly` + suporte a Bearer JWT) utilizando o único client confidencial `kuasys-backend-client` ao conectar o frontend.
- [ ] Reintroduzir módulo de imagens (`RN-CAT-12`) integrado a **SeaweedFS (S3)** no Docker Compose, aceitando uploads em **WebP** convertidos pelo frontend (com abstração `ImagemStorageService`).
