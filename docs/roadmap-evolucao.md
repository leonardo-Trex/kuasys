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

## Fase 2 — Completude das Regras de Negócio do E-commerce

- [ ] **Concorrência Otimista (`RN-GER-02`)**:
  - [ ] Adicionar `@Version` em `BaseEntity` *(do `TODO_REFACTOR.md`)* para proteger atualizações concorrentes de estoque e pedidos.
- [ ] **Estoque, Endereço e Ciclo de Vida do Pedido (`RN-PED-06` a `RN-PED-09`)**:
  - [ ] Validar `quantidade > 0`, disponibilidade e baixar `Edicao.estoque` atomicamente no `POST /pedidos`, com estorno automático ao cancelar.
  - [ ] Implementar job agendado (`quarkus-scheduler`) para cancelar automaticamente pedidos em `PENDENTE`/`AGUARDANDO_PAGAMENTO` há mais de **24 horas**, estornando o estoque.
  - [ ] Exigir `enderecoId` próprio no `POST /pedidos` e gravar **snapshot imutável** dos dados de entrega no `Pedido`.
  - [ ] Implementar máquina de estados de `StatusPedido` (MVP sem gateway externo): cliente cancela em `PENDENTE`/`AGUARDANDO_PAGAMENTO`; `admin` avança transições (`AGUARDANDO_PAGAMENTO -> PAGO -> ENVIADO -> ENTREGUE`) e cancela antes de `ENTREGUE`.
  - [ ] Expor itens e snapshot de entrega no `PedidoResponseDTO` (com `usuarioId` como `Long`).
- [ ] **Carrinho de Compras Persistente e Multi-dispositivo no Redis (`RN-CAR-01` a `RN-CAR-04`)**:
  - [ ] Adicionar serviço `redis` (com persistência AOF/RDB e volume dedicado) no `docker-compose.yml` e dependência `quarkus-redis-client` no `pom.xml`.
  - [ ] Implementar armazenamento do carrinho no Redis indexado pelo usuário autenticado (`carrinho:{keycloakId}`) com **TTL de 30 dias** (renovado a cada interação), guardando `edicaoId` + `quantidade` e resolvendo preço/estoque vigentes no PostgreSQL.
  - [ ] Substituir o `CarrinhoRepository` JPA comentado pela implementação Redis, expor `/carrinho` (`user`/`admin`) e integrar checkout com `Pedido` (limpando a chave Redis após confirmação da transação e removendo `Pedido.tokenSessao`).
- [ ] **Gestão Completa de Endereços (`RN-END-05`, `RN-END-06`)**:
  - [ ] Implementar troca de endereço principal (`PATCH /enderecos/{id}/principal`) garantindo exatamente 1 principal ativo por usuário.
  - [ ] Implementar `DELETE /enderecos/{id}` (com ownership e reeleição de principal).
  - [ ] *(Em aberto para revisão futura)* Definir e implementar autoedição de perfil (`PUT /usuarios/me`).
- [ ] **Catálogo Completo (`RN-CAT-07` a `RN-CAT-11`)**:
  - [ ] Concluir o módulo de **Créditos** (`FuncaoCredito`: `ROTEIRISTA`, `DESENHISTA`, `ARTE_FINALISTA`, `COLORISTA`, `LETRISTA`, `CAPISTA`, `TRADUTOR`; `CreditoMapper`, `CreditoServiceImpl`, `CreditoResource` com `admin`/`@PermitAll`).
  - [ ] Validar regra `Edicao` × `Colecao` × `Editora` (`colecao` opcional para *one-shots*; se informada, `edicao.editora == colecao.editora`).
  - [x] Validar `dataFimPublicacao >= dataInicioPublicacao` e expor `completa` em `ColecaoResponseDTO` *(antecipado e concluído na Fase 1B)*.
  - [ ] Atualizar `classDiagram.plantuml` para refletir o modelo consolidado. *(Mídia com SeaweedFS/WebP, Wishlist, pagamento real e frete permanecem no backlog futuro.)*

---

## Fase 3 — Refatoração de Domínio, Performance e Infraestrutura *(integra `TODO_REFACTOR.md`)*

### Domínio Rico
- [ ] Reduzir setters públicos nas entidades.
- [ ] Criar construtores ricos validando invariantes obrigatórias.
- [ ] Transformar `Produto` em modelo mais imutável (alterações via métodos semânticos como `alterarPreco`, `baixarEstoque`, `reporEstoque`).
- [ ] Criar métodos de domínio para `Pedido` (ex.: `transitarPara`, `cancelar`, `adicionarItem` com validação).
- [ ] Evoluir `valueOf(Long id)` nos enums para sinalizar códigos inválidos explicitamente.

### Performance e Banco de Dados
- [ ] Adicionar **paginação, ordenação e filtros** em todos os endpoints de listagem (`GET`).
- [ ] Revisar `FetchType` em todos os relacionamentos.
- [ ] Revisar e eliminar consultas **N+1** com `@EntityGraph`, `JOIN FETCH` ou projeções DTO.
- [ ] Adotar **Flyway** ou **Liquibase** para migrations versionadas, substituindo `hibernate-orm.schema-management.strategy=update` em `%prod` e limpando dados duplicados do `import.sql`.

---

## Fase 4 — Qualidade, Observabilidade e Prontidão para Produção

### Cobertura de Testes *(integra `TODO_REFACTOR.md`)*
- [ ] Testes dos helpers `add`/`remove` das entidades (`Usuario`, `Colecao`, `Editora`, `Quadrinho`, `Pedido`).
- [ ] Testes dos `AttributeConverter`s e mappers MapStruct.
- [ ] Testes unitários dos services ainda sem cobertura (`Colecao`, `Edicao`, `Editora`, `Quadrinista`, `Usuario`, `Keycloak`).
- [ ] Testes dos repositories com PostgreSQL real (DevServices / Testcontainers em perfil dedicado).

### Operação, Frontend (BFF), Mídia Futura, Soft Delete e Segurança de Borda
- [ ] **Soft Delete Global em todos os CRUDs (`RN-GER-01`, `RN-USR-07`)** *(backlog futuro)*: adicionar `ativo` (padrão `true`) em `BaseEntity`, migrar todos os `DELETE` para inativação lógica (`ativo = false`), filtrar registros ativos nas consultas padrão, desabilitar conta no Keycloak ao inativar `Usuario` e definir política de consulta/reativação de inativos pelo `admin`.
- [ ] Evoluir `quarkus.oidc.application-type` para **`hybrid`** (arquitetura **BFF — Backend-for-Frontend** com cookie `HttpOnly` + suporte a Bearer JWT) utilizando o único client confidencial `kuasys-backend-client` ao conectar o frontend.
- [ ] Reintroduzir módulo de imagens (`RN-CAT-12`) integrado a **SeaweedFS (S3)** no Docker Compose, aceitando uploads em **WebP** convertidos pelo frontend (com abstração `ImagemStorageService`).
- [ ] Configurar CORS por perfil, headers de segurança HTTP e rate limiting.
- [ ] Adicionar Health Checks (`quarkus-smallrye-health`), métricas (`quarkus-micrometer`) e logging estruturado com correlation ID.
- [ ] Implementar auditoria básica (`createdBy` / `updatedBy` a partir do `CurrentUserService`).
