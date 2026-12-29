# Roadmap de Evolução — Kuasys

> **Objetivo**: consolidar em fases priorizadas a evolução técnica e de produto do **Kuasys**, integrando os achados do [Diagnóstico Arquitetural](diagnostico-arquitetural.md), da [Auditoria de Segurança](seguranca.md), das [Regras de Negócio](regras-de-negocio.md) e todos os itens originalmente listados em `TODO_REFACTOR.md`.

---

## Concluído Recentemente

- [x] **Migração para remover o Lombok** *(migrado do antigo `TODO_REFACTOR.md`)* — todas as 12 entidades, 4 enums e `pom.xml` migrados para Java explícito.
- [x] **Padronização de Roles (RBAC) e política *fail-closed*** — constantes `Roles` (`admin`/`user`), anotações explícitas em todos os Resources e `quarkus.security.jaxrs.deny-unannotated-endpoints=true`.
- [x] **Validação de propriedade (*ownership* / anti-IDOR) e rotas `/me`** — `CurrentUserService`, remoção de `usuarioId` em `PedidoCreateDTO`, `GET /usuarios/me`, `GET /enderecos/me`, `GET /pedidos/me`, `GET /pedidos` e `GET /pedidos/{id}`.
- [x] **Suíte inicial de testes de segurança e ownership** — 44 testes automatizados (`EndpointSecurityTest`, `OwnershipEndpointTest`, `CurrentUserServiceTest`, `EnderecoServiceOwnershipTest`, `PedidoServiceTest`, `QuadrinhoServiceTest`).

---

## Fase 0 — Hardening Imediato de Segurança (Prioridade Máxima)

- [ ] **SEC-01**: Remover `src/main/resources/META-INF/resources/private.pem` e `public.pem` (expostos via HTTP estático e versionados no Git).
- [x] **SEC-02**: Client/realm antigo substituído por novo client confidencial (segredo antigo no histórico Git não possui mais validade operacional).
- [ ] **SEC-04**: Remover dependências de segurança redundantes/mortas no `pom.xml` (`jbcrypt`, `quarkus-keycloak-authorization` se não usada, revisar `smallrye-jwt*`).
- [ ] **SEC-06**: Alinhar `quarkus.keycloak.admin-client.client-id=kuasys-backend-client` para unificar OIDC e Admin Client em **1 único client confidencial** com `${KEYCLOAK_CLIENT_SECRET}` (e atualizar `.env.example`).
- [ ] **SEC-05**: Atualizar `openapi.yaml` para Authorization Code + PKCE e corrigir o escopo do cadeado em rotas `@PermitAll`.
- [ ] **SEC-08**: Endurecer `ImagemResource` (caminho configurável via `@ConfigProperty`, proteção contra symlinks com `toRealPath()`, validação de nome de arquivo).
- [ ] **SEC-10**: Restringir `quarkus.hibernate-orm.log.sql=true` ao perfil `%dev`.

---

## Fase 1 — Correção de Bugs, Validação e Padronização de Contratos

### Correções de Bugs Latentes
- [ ] **BUG-01**: Remover `GET /usuarios/login/{login}`, `UsuarioService.findByLogin` e `UsuarioRepository.findByLogin` (o login no Keycloak já é o `email`, coberto por `GET /usuarios/email/{email}`).
- [ ] **BUG-02 / BUG-07**: Integrar `UsuarioServiceImpl.create` e `delete` com `KeycloakService` (criação transacional com rollback compensatório no Keycloak + sincronização de desativação/exclusão).
- [ ] **BUG-04**: Implementar `QuadrinistaService.update` e `PUT /quadrinistas/{id}` (ou remover o endpoint stub que retorna `200 OK` sem efeito).
- [ ] **BUG-05**: Adicionar `@Converter(autoApply = true)` em `StatusPedidoConverter` e corrigir a definição de coluna em `Pedido.statusPedido`.
- [ ] **BUG-06**: Validar IDs de associações em `EdicaoServiceImpl.create`/`update` e incluir atualização de `estoque` e `nomeImagem`.
- [ ] **BUG-08**: Tratar `null` em `findById`, `update` e `delete` de todos os services (retornando `404 Not Found` em vez de `200` vazio ou `500` NPE).

### Validação e Tratamento de Erros *(integra `TODO_REFACTOR.md`)*
- [ ] Aplicar **Bean Validation** (`@NotBlank`, `@NotNull`, `@Positive`, `@Email`, `@Size`) em todos os DTOs de entrada e adicionar `@Valid` em `UsuarioResource`, `QuadrinistaResource` e `PedidoResource`.
- [ ] Implementar validação customizada de **CPF**, **CEP** e **ISBN**.
- [ ] Criar `ExceptionMapper`s globais padronizados em `ProblemDetail` (RFC 7807) para `ConstraintViolationException`, `NotFoundException`, `ForbiddenException` e conflitos de unicidade/FK (`409 Conflict`).

### Alinhamento de Contratos DTO / API
- [ ] Padronizar `EdicaoResponseDTO` (incluir `estoque` e `nomeImagem`, remover duplicidade `tipoCapaId`/`tipoCapa`) e alinhar `nomeEdicao` vs. `nome`.
- [ ] Padronizar `PedidoResponseDTO` (`usuarioId` como `Long`, incluir lista de itens e verificar `statusPedidoId`).
- [ ] Decidir destino de `ColecaoUpdateDTO`, incluir `editora`/`isCompleta` em `ColecaoResponseDTO` e expor `isPrincipal` em `EnderecoResponseDTO`.
- [ ] Limpar código morto/comentado (`UsuarioServiceImpl.update`, `PedidoService.finalizarCompra`, `CarrinhoRepository` se não usado).

---

## Fase 2 — Completude das Regras de Negócio do E-commerce

- [ ] **Soft Delete Global e Concorrência (`RN-GER-01`, `RN-GER-02`)**:
  - [ ] Adicionar `ativo` (padrão `true`) e `@Version` em `BaseEntity` *(do `TODO_REFACTOR.md`)* e migrar todas as operações `DELETE` para soft delete (`ativo = false`), filtrando registros ativos nas consultas padrão.
  - [ ] Sincronizar soft delete de `Usuario` desabilitando a conta correspondente no Keycloak (`RN-USR-07`).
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
  - [ ] Implementar `DELETE /enderecos/{id}` (soft delete com ownership e reeleição de principal).
  - [ ] *(Em aberto para revisão futura)* Definir e implementar autoedição de perfil (`PUT /usuarios/me`).
- [ ] **Catálogo Completo (`RN-CAT-07` a `RN-CAT-12`)**:
  - [ ] Concluir o módulo de **Créditos** (`FuncaoCredito`: `ROTEIRISTA`, `DESENHISTA`, `ARTE_FINALISTA`, `COLORISTA`, `LETRISTA`, `CAPISTA`, `TRADUTOR`; `CreditoMapper`, `CreditoServiceImpl`, `CreditoResource` com `admin`/`@PermitAll`).
  - [ ] Validar regra `Edicao` × `Colecao` × `Editora` (`colecao` opcional para *one-shots*; se informada, `edicao.editora == colecao.editora`).
  - [ ] Validar `dataFimPublicacao >= dataInicioPublicacao` e expor `isCompleta` em `ColecaoResponseDTO`.
  - [ ] Pavimentar abstração `ImagemStorageService` (desacoplada do filesystem local, com caminho configurável via `@ConfigProperty`) para futura integração com **SeaweedFS (S3)** no Docker e uploads em **WebP** convertidos pelo frontend.
  - [ ] Atualizar `classDiagram.plantuml` para refletir o modelo consolidado. *(Wishlist, pagamento real, frete e SeaweedFS/WebP permanecem no backlog futuro.)*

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

### Operação, Frontend (BFF) e Segurança de Borda
- [ ] Evoluir `quarkus.oidc.application-type` para **`hybrid`** (arquitetura **BFF — Backend-for-Frontend** com cookie `HttpOnly` + suporte a Bearer JWT) utilizando o único client confidencial `kuasys-backend-client` ao conectar o frontend.
- [ ] Configurar CORS por perfil, headers de segurança HTTP e rate limiting.
- [ ] Adicionar Health Checks (`quarkus-smallrye-health`), métricas (`quarkus-micrometer`) e logging estruturado com correlation ID.
- [ ] Implementar auditoria básica (`createdBy` / `updatedBy` a partir do `CurrentUserService`).
