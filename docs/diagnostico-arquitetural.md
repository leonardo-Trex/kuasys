# Diagnóstico Arquitetural, Estrutural e de Inconsistências — Kuasys

> **Objetivo**: registrar de forma objetiva todos os bugs latentes, inconsistências de contrato e fragilidades estruturais/arquiteturais identificados na auditoria do código atual — **sem alterá-los neste momento** — para orientar correções priorizadas no [Roadmap de Evolução](roadmap-evolucao.md).
>
> *Questões específicas de segurança estão detalhadas em [Segurança](seguranca.md).*

---

## 1. Bugs Latentes e Inconsistências Funcionais

| ID | Severidade | Localização | Problema Identificado | Impacto |
|---|---|---|---|---|
| **BUG-01** | Crítica | `UsuarioRepository.findByLogin` (`src/main/java/br/unitins/repository/UsuarioRepository.java:20-23`) | Executa `find("login", login)`, mas a entidade `Usuario` **não possui o atributo `login`** (apenas `email`, `cpf`, `nome` e `keycloakId`). | Qualquer chamada a `GET /usuarios/login/{login}` falha em runtime com erro de consulta HQL/JPQL do Hibernate (`500`). |
| **BUG-02** | Crítica | `UsuarioServiceImpl.create` (`src/main/java/br/unitins/service/UsuarioServiceImpl.java:60-66`) | Não chama `KeycloakService.cadastrarUsuario`, descarta `UsuarioCreateDTO.senha()` e persiste `Usuario` com `keycloakId == null`, violando `@Column(nullable = false)` em `tb_usuario.keycloak_id`. | `POST /usuarios` falha ao persistir no PostgreSQL (`500`) e nunca cria a conta no Keycloak. |
| **BUG-03** | Crítica | `PedidoServiceImpl.createPedido` (`src/main/java/br/unitins/service/PedidoServiceImpl.java:53-91`) | Não verifica se `Edicao.estoque` comporta a quantidade solicitada, não decrementa o estoque e não valida `quantidade <= 0` nem `edicao.getPreco() == null`. | Possibilidade de overselling (venda sem estoque), pedidos com quantidade zero/negativa e `NullPointerException`. |
| **BUG-04** | Alta | `QuadrinistaResource.alterar` (`src/main/java/br/unitins/resource/QuadrinistaResource.java:70-79`) | Método `PUT /quadrinistas/{id}` retorna `200 OK` sem chamar nenhum serviço (código comentado com `TODO`). | Falso positivo para o cliente: aparenta sucesso, mas nenhum dado é alterado. |
| **BUG-05** | Alta | `StatusPedidoConverter` + `Pedido.statusPedido` (`src/main/java/br/unitins/converter/StatusPedidoConverter.java`, `src/main/java/br/unitins/model/Pedido.java:31-35`) | `StatusPedidoConverter` não tem `@Converter` (ao contrário dos demais converters) e `Pedido.statusPedido` declara `@Column(length = 50)` enquanto o conversor retorna `Long`. | Inconsistência de mapeamento JPA/DDL e risco de comportamento divergente entre ambientes/dialetos. |
| **BUG-06** | Alta | `EdicaoServiceImpl.create` / `update` (`src/main/java/br/unitins/service/EdicaoServiceImpl.java:67-105`) | Não valida se `editoraId`, `quadrinhoId`, `colecaoId` ou `tipoCapaId` existem; `update` não atualiza `estoque` nem `nomeImagem` e lança `NullPointerException` se `id` não existir. | Criação de edições com associações nulas/inválidas, impossibilidade de atualizar estoque/imagem via `PUT` e erros `500`. |
| **BUG-07** | Alta | `UsuarioServiceImpl.delete` (`src/main/java/br/unitins/service/UsuarioServiceImpl.java:90-95`) | Exclui apenas no banco local (`repository.deleteById(id)`) sem remover ou desativar o usuário no Keycloak (`KeycloakService.deletarUsuario`). | Usuário deletado no banco continua conseguindo emitir JWT válido no Keycloak (estado dessincronizado). |
| **BUG-08** | Média | `findById` / `update` / `delete` nos Services de catálogo e usuário (`ColecaoServiceImpl`, `EdicaoServiceImpl`, `EditoraServiceImpl`, `QuadrinhoServiceImpl`, `QuadrinistaServiceImpl`, `UsuarioServiceImpl`) | `findById` não verifica `null` (retornando `200 OK` com corpo vazio); `update` não verifica `null` (lançando `NullPointerException` -> `500`); `delete` ignora o retorno booleano de `deleteById` (retornando `204` mesmo quando ID não existe). | Semântica HTTP incorreta e falhas não tratadas em cenários comuns de cliente. |

---

## 2. Inconsistências de Contratos (DTOs, Mappers e API)

1. **`ColecaoUpdateDTO` órfão**: existe `src/main/java/br/unitins/dto/colecao/ColecaoUpdateDTO.java` (com os mesmos campos de `ColecaoCreateDTO`), mas `ColecaoResource.alterar` e `ColecaoService.update` continuam usando `ColecaoCreateDTO`.
2. **Assimetria em `EdicaoCreateDTO` vs. `EdicaoResponseDTO`**:
   - Entrada usa `nomeEdicao`, saída usa `nome` (mapeado manualmente em `EdicaoMapper`).
   - `EdicaoResponseDTO` expõe **ambos** `Long tipoCapaId` e `TipoCapa tipoCapa` (redundante) e **omite** `estoque` e `nomeImagem` (impedindo o frontend de exibir disponibilidade e capa da edição!).
3. **Inconsistência em `PedidoResponseDTO`**:
   - `usuarioId` está tipado como `String` em vez de `Long` (diferente de `EnderecoResponseDTO`, que usa `Long`).
   - Não expõe a lista de itens do pedido (`List<ItemPedidoDTO> itens` está comentado).
   - Possui comentário `FIXME` indicando inconsistência histórica no mapeamento de `statusPedidoId`.
4. **Omissões em DTOs de resposta**:
   - `ColecaoResponseDTO` não inclui `editora` nem o campo calculado `isCompleta`.
   - `EnderecoResponseDTO` omite `isPrincipal` (comentado).
   - `CreditoResponseDTO` contém apenas `String funcao` (sem referência ao `Quadrinho` ou `Quadrinista`).
5. **Métodos stub / código morto em interfaces e implementações**:
   - `PedidoService.finalizarCompra(String usuarioId)` retorna `null`.
   - `UsuarioServiceImpl.update(Long id, UsuarioCreateDTO usuario)` retorna `null` e não está declarado em `UsuarioService`.
   - `CreditoServiceImpl.java` e `CarrinhoRepository.java` estão 100% comentados.
   - `Pedido.tokenSessao` existe na tabela `tb_pedido`, mas nunca é lido nem gravado.
   - `Usuario.perfil` é `@Transient` e sem setter (sempre `null`).
6. **Divergência no domínio `Pedido` × `Endereco`**:
   - Não há vínculo entre `Pedido` e `Endereco` (nem snapshot do endereço de entrega), inviabilizando o fluxo de envio físico de um e-commerce.
7. **Redundância estrutural em `Edicao` × `Colecao` × `Editora`**:
   - `Edicao` possui FK direta para `editora_id` e também para `colecao_id`, sendo que `Colecao` já possui `editora_id`. Sem regra explícita de validação, uma edição pode apontar para uma editora diferente da coleção à qual pertence.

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
