# Diagnóstico Arquitetural, Estrutural e de Inconsistências — Kuasys

> **Objetivo**: registrar de forma objetiva todos os bugs latentes, inconsistências de contrato e fragilidades estruturais/arquiteturais identificados na auditoria do código atual — **sem alterá-los neste momento** — para orientar correções priorizadas no [Roadmap de Evolução](roadmap-evolucao.md).
>
> *Questões específicas de segurança estão detalhadas em [Segurança](seguranca.md).*

---

## 1. Bugs Latentes e Inconsistências Funcionais

| ID | Severidade | Localização | Problema Identificado | Impacto |
|---|---|---|---|---|
| **BUG-01** | Crítica *(resolvida — Fase 1A)* | `UsuarioRepository` / `UsuarioResource` | Endpoint `GET /usuarios/login/{login}` e `findByLogin` removidos na Fase 1A. | Resolvido. |
| **BUG-02** | Crítica *(resolvida — Fase 1A)* | `UsuarioServiceImpl.create` | Integrado com `KeycloakService.cadastrarUsuario(..., Perfil.USUARIO)` com checagem prévia de unicidade (`409`) e rollback compensatório no Keycloak. | Resolvido. |
| **BUG-03** | Crítica *(resolvida — Fase 2A)* | `PedidoServiceImpl.createPedido` / `Produto` | Validação de quantidade, disponibilidade, baixa atômica de estoque com `@Version`, estorno no cancelamento e job de expiração 24h implementados na Fase 2A. | Resolvido. |
| **BUG-04** | Alta *(resolvida — Fase 1A)* | `QuadrinistaResource.alterar` / `QuadrinistaServiceImpl.update` | Implementado `update` completo com validação `404` e `@Valid`. | Resolvido. |
| **BUG-05** | Alta *(resolvida — Fase 1A)* | `StatusPedidoConverter` + `Pedido.statusPedido` | Adicionado `@Converter(autoApply = true)` e removido `length = 50` da coluna `Long`. | Resolvido. |
| **BUG-06** | Alta *(resolvida — Fase 1A)* | `EdicaoServiceImpl.create` / `update` | Valida existência de `Editora`, `Quadrinho`, `Colecao` (opcional) e `TipoCapa`, e atualiza `estoque` no `update`. | Resolvido. |
| **BUG-07** | Alta *(resolvida — Fase 1A)* | `UsuarioServiceImpl.delete` | Sincronizado com `KeycloakService.deletarUsuario(keycloakId)` na Fase 1A (evoluirá para soft delete na Fase 2). | Resolvido. |
| **BUG-08** | Média *(resolvida — Fase 1A)* | Services de catálogo e usuário | Todos os `findById`, `update` e `delete` agora lançam `NotFoundException` (`404`) em `ProblemDetail`. | Resolvido. |

---

## 2. Inconsistências de Contratos (DTOs, Mappers e API)

1. ~~`ColecaoUpdateDTO` órfão~~ *(resolvido na Fase 1B — removido)*.
2. ~~Assimetria em `EdicaoCreateDTO` vs. `EdicaoResponseDTO`~~ *(resolvido na Fase 1B — `nome` unificado, `nomeImagem` removido temporariamente, `estoque` exposto e `tipoCapaId` redundante removido)*.
3. ~~Inconsistência em `PedidoResponseDTO`~~ *(resolvido na Fase 1B — `usuarioId` como `Long`, `StatusPedido` tipado e lista `itens` via `ItemPedidoResponseDTO`)*.
4. ~~Omissões em `ColecaoResponseDTO`, `EnderecoResponseDTO` e `CreditoResponseDTO`~~ *(resolvidas nas Fases 1B e 2C — `CreditoResponseDTO` agora retorna `id`, `FuncaoCredito`, `quadrinho` e `quadrinista`)*.
5. ~~Código inacabado (`finalizarCompra`, `UsuarioServiceImpl.update`, `CarrinhoRepository`, `Pedido.tokenSessao`, `CreditoServiceImpl`)~~ *(todos resolvidos até a Fase 2C)*. Apenas `Usuario.perfil` permanece `@Transient` (papéis geridos no Keycloak).
6. ~~Divergência no domínio `Pedido` × `Endereco`~~ *(resolvido na Fase 2A — `@Embeddable EnderecoEntrega` como snapshot imutável no `Pedido`)*.
7. ~~Redundância estrutural sem validação em `Edicao` × `Colecao` × `Editora`~~ *(resolvido na Fase 2C — `EdicaoServiceImpl` valida `edicao.editora == colecao.editora`)*.

---

## 3. Problemas Estruturais e Arquiteturais

### 3.1 Bean Validation Ineficaz (`quarkus-hibernate-validator`)
- A dependência está no `pom.xml` e vários endpoints anotam parâmetros com `@Valid` (`ColecaoResource`, `EdicaoResource`, `EditoraResource`, `EnderecoResource`, `QuadrinhoResource`).
- **Porém, nenhum DTO (`*CreateDTO` / `*UpdateDTO`) possui anotações de validação** (`@NotBlank`, `@NotNull`, `@Positive`, `@Email`, `@Size`, etc.). Na prática, o `@Valid` atual não valida nenhum campo.
- Além disso, `UsuarioResource`, `QuadrinistaResource` e `PedidoResource` sequer possuem `@Valid`.

### 3.2 Tratamento Global de Exceções Incompleto
- Existe apenas `ValidationExceptionMapper` (mapeando `ValidationException` para `ProblemDetail` no padrão RFC 7807).
- Não há mappers padronizados para:
  - `ConstraintViolationException` (Bean Validation) -> deveria retornar `400` com mapa campo/erro em `ProblemDetail`.
  - `NotFoundException` / `ForbiddenException` -> respostas não padronizadas em `ProblemDetail`.
  - Violações de integridade do banco (`PersistenceException` / `ConstraintViolationException` do Hibernate para CPF, e-mail ou ISBN duplicados, ou exclusão com FK referenciada) -> hoje estouram como `500 Internal Server Error`.

### 3.3 Escalabilidade, Performance e Persistência *(resolvido — Fases 2A, 3B e 3C)*
- ~~Ausência de paginação, ordenação e filtros~~ *(resolvido na Fase 3B — contrato `PageResponseDTO<T>` com whitelist de ordenação e filtros em todos os `GET` de listagem)*.
- ~~Risco de consultas N+1 e `EAGER` implícito~~ *(resolvido na Fase 3B — `FetchType.LAZY` em todos os relacionamentos, `JOIN FETCH` em `Edicao`/`Credito`/`Endereco`/`findById*`/`findExpiradosAntesDe` e paginação em 2 etapas em `Colecao` e `Pedido`)*.
- ~~Ausência de controle de concorrência otimista (`@Version`)~~ *(resolvido na Fase 2A — `@Version` em `BaseEntity` e mapeamento `409 Conflict`)*.
- ~~Gestão de schema sem migrations versionadas e `import.sql` sujo~~ *(resolvido na Fase 3C — Flyway com `V1__create_initial_schema.sql`, `schema-management.strategy=validate` e seed limpo exclusivo de `%dev` em `db/dev-seed/V2__dev_seed.sql`)*.

### 3.4 Encapsulamento do Domínio *(resolvido — Fase 3A)*
- ~~Entidades anêmicas com setters públicos e enums retornando `null` silenciosamente~~ — resolvido na **Fase 3A**: todas as 11 entidades adotam construtores `protected` (JPA) + construtores ricos com validação de invariantes e métodos semânticos (`alterarPreco`, `ajustarEstoque`, `adicionarItem`, `atualizar`, `marcarComoPrincipal`, `ativar`/`desativar`), e os 5 enums lançam `ValidationException` em códigos inválidos no `valueOf(Long id)`.

### 3.5 Observabilidade e Operação *(resolvido — Fases 0 e 4B)*
- ~~Ausência de health checks, métricas e logging com correlation ID~~ *(resolvido na Fase 4B — `quarkus-smallrye-health` em `/q/health`, `quarkus-micrometer` + Prometheus em `/q/metrics` com contadores de pedidos, `CorrelationIdFilter` com `X-Correlation-Id` e `MDC` `[corrId=...]`, e auditoria básica `criado_por`/`atualizado_por` via `AuditEntityListener` + `V2__add_audit_columns.sql`)*.
- ~~`ImagemResource` com caminho hardcoded~~ *(removido na Fase 0 — futura mídia com SeaweedFS S3 + WebP no backlog)*.

### 3.6 Cobertura de Testes *(resolvido em camada unitária/HTTP — Fase 4A)*
- **Cobertura atual** (**116 testes passando** em 22 suítes): RBAC HTTP (`EndpointSecurityTest`), ownership/anti-IDOR (`OwnershipEndpointTest`, `CurrentUserServiceTest`, `EnderecoServiceOwnershipTest`), validação/RFC 7807 (`ValidationAndErrorHandlingTest`, `CepAndIsbnValidatorTest`), domínio rico e relacionamentos (`DominioRicoTest`, `EntityRelationshipsTest`), converters e mappers (`ConvertersAndEnumMapperTest`, `MappersTest`), paginação e migrations (`PaginationAndFilteringTest`, `MigrationResourcesTest`), Redis cart (`CarrinhoRepositoryTest`, `CarrinhoServiceTest`) e **todos os Services** (`Colecao`, `Credito`, `Edicao`, `Editora`, `Endereco`, `Keycloak`, `Pedido`, `Quadrinho`, `Quadrinista`, `Usuario`).
- **Lacuna remanescente (backlog futuro)**: testes de integração dos repositories contra PostgreSQL real em perfil Maven dedicado (`-Pit`).

---

## 4. Diagrama de Classes (`classDiagram.plantuml`)

O arquivo [`classDiagram.plantuml`](../classDiagram.plantuml) foi atualizado na **Fase 2C** para refletir fielmente o modelo consolidado (incluindo `BaseEntity.version`, `Quadrinista`, `FuncaoCredito`, `Credito`, `StatusPedido`, `Produto` sem `nomeImagem`, `EnderecoEntrega`, `Edicao` com `LocalDate` e FK para `Editora`/`Colecao`, e `Carrinho` em Redis).
