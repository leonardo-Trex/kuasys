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
- [ ] **SEC-02**: Rotacionar o `client_secret` antigo presente no histórico Git (e avaliar limpeza de histórico se o repositório for público).
- [ ] **SEC-04**: Remover dependências de segurança redundantes/mortas no `pom.xml` (`jbcrypt`, `quarkus-keycloak-authorization` se não usada, revisar `smallrye-jwt*`).
- [ ] **SEC-06**: Separar `${KEYCLOAK_CLIENT_SECRET}` em variáveis distintas para `quarkus.oidc` (`kuasys-backend-client`) e `quarkus.keycloak.admin-client` (`kuasys-client`).
- [ ] **SEC-05**: Atualizar `openapi.yaml` para Authorization Code + PKCE e corrigir o escopo do cadeado em rotas `@PermitAll`.
- [ ] **SEC-08**: Endurecer `ImagemResource` (caminho configurável via `@ConfigProperty`, proteção contra symlinks com `toRealPath()`, validação de nome de arquivo).
- [ ] **SEC-10**: Restringir `quarkus.hibernate-orm.log.sql=true` ao perfil `%dev`.

---

## Fase 1 — Correção de Bugs, Validação e Padronização de Contratos

### Correções de Bugs Latentes
- [ ] **BUG-01**: Corrigir ou remover `UsuarioRepository.findByLogin` / `GET /usuarios/login/{login}` (atributo `login` não existe em `Usuario`).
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

- [ ] **Estoque e Concorrência**:
  - [ ] Adicionar `@Version` em `BaseEntity` *(do `TODO_REFACTOR.md`)*.
  - [ ] Validar quantidade `> 0`, verificar disponibilidade e baixar `Edicao.estoque` atomicamente no `PedidoServiceImpl.createPedido` (com estorno em caso de cancelamento).
- [ ] **Ciclo de Vida Completo do Pedido**:
  - [ ] Vincular `Endereco` de entrega ao `Pedido` (como snapshot imutável dos dados de entrega no momento da compra).
  - [ ] Implementar máquina de estados para `StatusPedido` (`PENDENTE -> AGUARDANDO_PAGAMENTO -> PAGO -> ENVIADO -> ENTREGUE / CANCELADO`) e respectivos endpoints.
  - [ ] Definir e implementar estratégia de **Carrinho de Compras** (backend vs. frontend).
- [ ] **Gestão Completa de Endereços e Conta**:
  - [ ] Implementar troca de endereço principal (`PATCH /enderecos/{id}/principal`) garantindo unicidade de principal por usuário.
  - [ ] Implementar `DELETE /enderecos/{id}` (com ownership e reeleição de principal).
  - [ ] Implementar `PUT /usuarios/me` (com validação de campos editáveis e sincronização com Keycloak) e definir política de soft delete (`ativo = false`).
- [ ] **Catálogo Completo**:
  - [ ] Concluir o módulo de **Créditos** (`CreditoMapper`, `CreditoServiceImpl`, `CreditoResource` com RBAC `admin`/`@PermitAll`).
  - [ ] Implementar upload seguro de imagens de capa (restrito a `admin`) e regra de consistência `Edicao.editora` × `Colecao.editora`.
  - [ ] Atualizar `classDiagram.plantuml` para refletir o modelo consolidado.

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

### Operação e Segurança de Borda
- [ ] Configurar CORS por perfil, headers de segurança HTTP e rate limiting.
- [ ] Adicionar Health Checks (`quarkus-smallrye-health`), métricas (`quarkus-micrometer`) e logging estruturado com correlation ID.
- [ ] Implementar auditoria básica (`createdBy` / `updatedBy` a partir do `CurrentUserService`).
