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
| **BUG-03** | Crítica | `PedidoServiceImpl.createPedido` (`src/main/java/br/unitins/service/PedidoServiceImpl.java:53-91`) | Validação de `quantidade > 0` foi ativada via Bean Validation na Fase 1A, mas ainda não verifica nem decrementa `Edicao.estoque` (previsto na Fase 2 com `@Version`). | Possibilidade de overselling (venda sem estoque). |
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
4. ~~Omissões em `ColecaoResponseDTO` e `EnderecoResponseDTO`~~ *(resolvido na Fase 1B — `editora`/`completa` e `principal` expostos)*. Ainda pendente na Fase 2: `CreditoResponseDTO` (hoje contém apenas `String funcao`).
5. **Código inacabado ainda pendente (Fase 2)**:
   - ~~`PedidoService.finalizarCompra` e `UsuarioServiceImpl.update`~~ *(removidos na Fase 1B)*.
   - `CreditoServiceImpl.java` e `CarrinhoRepository.java` estão 100% comentados (serão reimplementados na Fase 2: `Credito` com `FuncaoCredito` e `Carrinho` em Redis).
   - `Pedido.tokenSessao` existe na tabela `tb_pedido` (será removido na Fase 2 com o carrinho autenticado no Redis).
   - `Usuario.perfil` é `@Transient` e sem setter (sempre `null`).
6. **Divergência no domínio `Pedido` × `Endereco`** *(previsto na Fase 2)*:
   - Não há vínculo/snapshot entre `Pedido` e `Endereco` de entrega.
7. **Redundância estrutural em `Edicao` × `Colecao` × `Editora`** *(previsto na Fase 2)*:
   - Ainda pendente validar `edicao.editora == colecao.editora` quando `colecao` é informada (`RN-CAT-07`).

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

### 3.3 Escalabilidade, Performance e Persistência
- **Ausência de paginação, ordenação e filtros**: todos os endpoints `GET` de coleção (`findAll`) carregam a tabela inteira na memória (`repository.findAll().list()`).
- **Risco de consultas N+1**: relacionamentos `LAZY` em `Edicao` (`colecao`, `editora`, `quadrinho`), `Colecao` (`edicoes`) e `Pedido` (`itens`) são percorridos pelos mappers durante listagens, disparando múltiplas queries extras por registro sem `@EntityGraph`, `JOIN FETCH` ou projeções DTO.
- **Ausência de controle de concorrência otimista (`@Version`)**: `BaseEntity` não possui `@Version`, tornando atualizações concorrentes de `Produto.estoque` vulneráveis a *lost updates*.
- **Gestão de schema sem migrations versionadas**:
  - `%dev` usa `drop-and-create` + `import.sql` (que contém dados de teste repetidos, como `'Layo'` duplicado em `tb_quadrinista` e 3 edições diferentes todas nomeadas `'Porradaria'`).
  - `%prod` usa `quarkus.hibernate-orm.schema-management.strategy=update`, prática desaconselhada em produção por risco de alterações destrutivas ou inconsistentes de schema. Recomenda-se **Flyway** ou **Liquibase**.

### 3.4 Encapsulamento do Domínio
- Conforme já registrado no antigo `TODO_REFACTOR.md`, entidades como `Produto` e `Edicao` expõem setters públicos para quase todos os atributos (modelo anêmico), sem construtores ricos nem métodos de domínio para proteger invariantes (ex.: baixar/estornar estoque em `Produto`, transitar status em `Pedido`).
- Enums (`GeneroQuadrinho`, `TipoCapa`, `StatusPedido`, `Perfil`) retornam `null` em `valueOf(Long id)` para códigos inválidos em vez de sinalizar erro explícito de domínio.

### 3.5 Observabilidade e Operação
- Não há extensões de health check (`quarkus-smallrye-health`), métricas (`quarkus-micrometer`) nem padrão uniforme de logging estruturado (apenas `KeycloakServiceImpl` declara `Logger`).
- `ImagemResource` usa caminho hardcoded em `System.getProperty("user.home") + "/kuasys/imagens"` em vez de `@ConfigProperty`, dificultando execução em containers/Docker.

### 3.6 Cobertura de Testes Desigual
- **Pontos fortes atuais** (44 testes passando): excelente cobertura de RBAC (`EndpointSecurityTest`), ownership/anti-IDOR HTTP (`OwnershipEndpointTest`), `CurrentUserServiceTest`, `EnderecoServiceOwnershipTest`, `PedidoServiceTest` e `QuadrinhoServiceTest`.
- **Lacunas existentes**:
  - Sem testes unitários para `ColecaoServiceImpl`, `EdicaoServiceImpl`, `EditoraServiceImpl`, `QuadrinistaServiceImpl`, `UsuarioServiceImpl` e `KeycloakServiceImpl`.
  - Sem testes para `AttributeConverter`s, mappers MapStruct, helpers de domínio (`add*`/`remove*`) e queries de repositórios com banco real (ex.: DevServices / Testcontainers).

---

## 4. Divergências de `classDiagram.plantuml` vs. Código Atual

O arquivo [`classDiagram.plantuml`](../classDiagram.plantuml) na raiz foi mantido intacto conforme decidido, mas diverge do código atual nos seguintes pontos:

| Elemento no `classDiagram.plantuml` | Estado Real no Código |
|---|---|
| Classe `Pessoa` | Renomeada para `Quadrinista` (`tb_quadrinista`). |
| `StatusPedido.PAGAMENTO_PENDENTE` | Substituído por `PENDENTE` e `AGUARDANDO_PAGAMENTO`. |
| `Edicao.dataPublicacao: LocalDateTime` | Tipado como `LocalDate`. |
| `Colecao.dataInicioPublicacao` / `dataFimPublicacao: LocalDateTime` | Tipados como `LocalDate`. |
| `Colecao.isCompleta: Boolean` | Não implementado na entidade nem no DTO. |
| `Usuario "1" -- "1..*" Perfil` | `Usuario.perfil` é campo único `@Transient`; roles são geridas no Keycloak. |
| `Credito.papel: String` | Atributo chamado `funcao`. |
| `Usuario.isAtivo: Boolean` | Atributo chamado `ativo`. |
| `BaseEntity.preencherDataCadastro()` | Substituído por `@CreationTimestamp` / `@UpdateTimestamp` (também possui `dataAtualizacao`). |
| `Produto.nomeImagem` | Presente em `Produto.java`, ausente no diagrama. |
| `Edicao` → `Editora` | FK direta `editora_id` existe em `Edicao.java`, ausente no diagrama. |
