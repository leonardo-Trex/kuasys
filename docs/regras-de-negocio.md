# Regras de Negócio — Kuasys

> **Propósito deste documento**: consolidar o modelo de domínio e as regras de negócio do e-commerce **Kuasys**, distinguindo com clareza o que **já está implementado** no código atual, o que **está parcialmente implementado** e quais **regras ainda precisam ser especificadas** para a evolução do produto.

---

## 1. Visão Geral do Domínio

O **Kuasys** é uma API REST de e-commerce especializado em quadrinhos (HQs), construída em **Quarkus 3 / Java 25** com persistência em PostgreSQL e gestão de identidade via Keycloak.

O sistema organiza-se em quatro subdomínios principais:
1. **Catálogo Editorial**: `Quadrinho`, `Quadrinista`, `Credito`, `Editora`, `Colecao`, `Produto` / `Edicao` e mídia (`ImagemResource`).
2. **Contas de Usuário**: `Usuario` (espelhado com `keycloak_id`) e `Perfil` (mapeado para roles no Keycloak).
3. **Endereços de Entrega**: `Endereco` vinculado a `Usuario`.
4. **Pedidos e Compras**: `Pedido`, `ItemPedido` e `StatusPedido` (com rascunho futuro de `Carrinho`).

---

## 2. Mapa de Entidades e Relacionamentos (Estado Atual do Código)

```mermaid
erDiagram
    USUARIO {
        Long id PK
        String keycloak_id UK
        String nome
        String email UK
        String cpf UK
        String telefone
        Boolean ativo
    }

    ENDERECO {
        Long id PK
        String logradouro
        String numero
        String complemento
        String bairro
        String cidade
        String estado
        String cep
        Boolean is_principal
        Long usuario_id FK
    }

    PEDIDO {
        Long id PK
        Long usuario_id FK
        String token_sessao
        LocalDateTime data_pedido
        Long status_pedido
        BigDecimal valor_total
    }

    ITEM_PEDIDO {
        Long id PK
        Long pedido_id FK
        Long produto_id FK
        Integer quantidade
        BigDecimal preco_unitario
    }

    PRODUTO_EDICAO {
        Long id PK
        String tipo_produto
        String nome
        String descricao
        BigDecimal preco
        Integer estoque
        String nome_imagem
        Integer numero
        LocalDate data_publicacao
        String isbn UK
        Integer tiragem
        Long codigo_tipo_capa
        String dimensoes
        Long colecao_id FK
        Long editora_id FK
        Long quadrinho_id FK
    }

    EDITORA {
        Long id PK
        String nome
        String cnpj
    }

    COLECAO {
        Long id PK
        String nome
        String descricao
        LocalDate data_inicio_publicacao
        LocalDate data_fim_publicacao
        Long editora_id FK
    }

    QUADRINHO {
        Long id PK
        String titulo
        String sinopse
        Long codigo_genero
    }

    QUADRINISTA {
        Long id PK
        String nome
        String nacionalidade
        LocalDate data_nascimento
    }

    CREDITO {
        Long id PK
        String funcao
        Long quadrinho_id FK
        Long quadrinista_id FK
    }

    USUARIO ||--o{ ENDERECO : "possui"
    USUARIO ||--o{ PEDIDO : "realiza"
    PEDIDO ||--o{ ITEM_PEDIDO : "contem"
    PRODUTO_EDICAO ||--o{ ITEM_PEDIDO : "vendido em"
    EDITORA ||--o{ COLECAO : "publica"
    EDITORA ||--o{ PRODUTO_EDICAO : "publica"
    COLECAO ||--o{ PRODUTO_EDICAO : "agrupa"
    QUADRINHO ||--o{ PRODUTO_EDICAO : "possui edicoes"
    QUADRINHO ||--o{ CREDITO : "possui creditos"
    QUADRINISTA ||--o{ CREDITO : "participa via"
```

### Enums de Domínio

| Enum | Valores e Códigos Persistidos | Observações |
|---|---|---|
| `GeneroQuadrinho` | `1: Ação`, `2: Aventura`, `3: Ficção Cientifica`, `4: Fantasia`, `5: Terror` | Persistido via `GeneroQuadrinhoConverter` (`@Converter(autoApply = true)`). |
| `TipoCapa` | `1: Brochura`, `2: Capa Dura`, `3: Especial`, `4: Luxo` | Persistido via `TipoCapaConverter` (`@Converter(autoApply = true)`). |
| `StatusPedido` | `1: Pendente`, `2: Aguardando Pagamento`, `3: Pago`, `4: Enviado`, `5: Entregue`, `6: Cancelado` | Conversor `StatusPedidoConverter` sem `@Converter` (ver diagnóstico). |
| `Perfil` | `1: Admin -> role "admin"`, `2: usuario -> role "user"` | `@Transient` em `Usuario`; autorização efetiva vive nas roles do Keycloak. |

---

## 3. Regras de Negócio por Contexto

### 3.1 Catálogo Editorial (`RN-CAT`)

#### Regras implementadas hoje
- **RN-CAT-01 (Acesso público de leitura)**: qualquer visitante (mesmo sem autenticação) pode listar e consultar quadrinhos, edições (incluindo busca por nome), editoras, coleções, quadrinistas e baixar imagens de capa (`@PermitAll`).
- **RN-CAT-02 (Gestão exclusiva de administradores)**: criar, alterar e excluir qualquer entidade do catálogo (`/quadrinhos`, `/edicoes`, `/editoras`, `/colecoes`, `/quadrinistas`) exige role `admin`.
- **RN-CAT-03 (Hierarquia de Produto)**: `Produto` utiliza herança `SINGLE_TABLE` (`tb_produto`) com discriminador `tipo_produto`, sendo `Edicao` o único tipo concreto atual (`EDICAO`).
- **RN-CAT-04 (Unicidade de ISBN)**: `Edicao.isbn` possui restrição `UNIQUE` e `NOT NULL` em banco (`length = 20`).
- **RN-CAT-05 (Entrega segura de imagens)**: `GET /imagens/{nomeArquivo}` serve apenas arquivos do tipo `image/*` contidos dentro de `${user.home}/kuasys/imagens`, rejeitando *Directory Traversal* com `403`.
- **RN-CAT-06 (Encapsulamento de coleções de domínio)**: listas de agregados (`Colecao.edicoes`, `Editora.colecoes`, `Quadrinho.edicoes`, `Quadrinho.creditos`) são expostas somente leitura (`Collections.unmodifiableList`) com métodos `add*`/`remove*` que sincronizam os dois lados do relacionamento.

#### Regras ausentes ou ainda não definidas
- **RN-CAT-LAC-01 (Créditos autorais)**: `Credito` liga `Quadrinho` a `Quadrinista` com uma `funcao` (ex.: Roteirista, Desenhista, Colorista), mas ainda não existe endpoint, serviço ativo ou enum padronizado de funções.
- **RN-CAT-LAC-02 (Consistência Editora × Coleção × Edição)**: `Edicao` referencia tanto `editora` quanto `colecao` (que por sua vez também referencia `editora`). Não há regra definindo se `edicao.editora` deve coincidir com `edicao.colecao.editora` (ex.: coedições são permitidas ou proibidas?).
- **RN-CAT-LAC-03 (Coleção completa)**: o diagrama de classes prevê `isCompleta` (calculado quando `dataFimPublicacao != null`), mas a regra não está implementada nem exposta no DTO.
- **RN-CAT-LAC-04 (Unicidade e validação de CNPJ)**: `Editora.cnpj` não possui restrição `UNIQUE`, `NOT NULL` nem validação de dígitos verificadores.
- **RN-CAT-LAC-05 (Upload e ciclo de vida de imagens)**: existe apenas download (`GET /imagens/{nomeArquivo}`), sem endpoint de upload, limites de tamanho/extensão ou limpeza de imagens órfãs.
- **RN-CAT-LAC-06 (Exclusão de itens referenciados)**: não está definida a política de exclusão de `Editora`, `Colecao`, `Quadrinho` ou `Edicao` já presentes em pedidos (ex.: soft delete / inativação de produto vs. bloqueio de exclusão).

---

### 3.2 Usuários e Contas (`RN-USR`)

#### Regras implementadas hoje
- **RN-USR-01 (Identidade federada no Keycloak)**: `Usuario` vincula-se ao Keycloak pela coluna `keycloak_id` (`UNIQUE`, `NOT NULL`), correspondendo ao claim `sub` do token JWT.
- **RN-USR-02 (Unicidade cadastral)**: `email` e `cpf` são únicos e obrigatórios na tabela `tb_usuario`.
- **RN-USR-03 (Estado inicial)**: todo usuário nasce com `ativo = true`.
- **RN-USR-04 (Autoconsulta de perfil)**: usuários autenticados (`user` ou `admin`) podem consultar seus próprios dados via `GET /usuarios/me`.
- **RN-USR-05 (Gestão administrativa)**: listagens, buscas por ID/nome/login/e-mail e exclusão de usuários são restritas a `admin`.
- **RN-USR-06 (Autocadastro previsto)**: `POST /usuarios` está anotado com `@PermitAll` para permitir cadastro público de novos clientes.

#### Regras ausentes ou ainda não definidas
- **RN-USR-LAC-01 (Fluxo unificado de cadastro)**: `UsuarioServiceImpl.create` ainda não cria o usuário no Keycloak via `KeycloakService.cadastrarUsuario(..., Perfil.USUARIO)` nem preenche `keycloakId` — a senha recebida no DTO é descartada.
- **RN-USR-LAC-02 (Edição do próprio perfil)**: `PUT /usuarios/{id}` está comentado; não existe `PUT /usuarios/me` nem regra de quais campos o cliente pode alterar (ex.: nome/telefone vs. CPF/e-mail imutáveis ou com revalidação).
- **RN-USR-LAC-03 (Inativação vs. exclusão definitiva)**: existe o campo `ativo`, mas `DELETE /usuarios/{id}` faz exclusão física local sem desativar/excluir no Keycloak nem considerar histórico de pedidos ou LGPD.
- **RN-USR-LAC-04 (Política de senha e validação cadastral)**: não há regras de complexidade de senha, validação de CPF, máscara/normalização de telefone ou verificação de e-mail.

---

### 3.3 Endereços de Entrega (`RN-END`)

#### Regras implementadas hoje
- **RN-END-01 (Propriedade estrita / anti-IDOR)**: um usuário com role `user` só pode criar endereços para si mesmo (`POST /enderecos`), listar os próprios (`GET /enderecos/me` ou `GET /enderecos/usuario/{proprioId}`), consultar (`GET /enderecos/{id}`) e alterar (`PUT /enderecos/{id}`) endereços que lhe pertencem. Acessos a endereços de terceiros retornam `403 Forbidden`.
- **RN-END-02 (Acesso administrativo)**: usuários com role `admin` podem listar todos os endereços (`GET /enderecos`) e consultar/atualizar endereços de qualquer usuário para fins de suporte.
- **RN-END-03 (Definição inicial de endereço principal)**: ao criar um endereço via `POST /enderecos`, se o usuário ainda não possui endereços cadastrados, o novo endereço nasce com `principal = true`; nos cadastros seguintes, nasce com `principal = false`.
- **RN-END-04 (Obrigatoriedade de campos)**: `logradouro`, `numero`, `bairro`, `cidade`, `estado` (UF de 2 caracteres), `cep`, `principal` e `usuario` são obrigatórios na entidade (`complemento` é opcional).

#### Regras ausentes ou ainda não definidas
- **RN-END-LAC-01 (Troca de endereço principal)**: não existe endpoint (ex.: `PATCH /enderecos/{id}/principal`) nem regra implementada que garanta a invariante *"exatamente um endereço principal ativo por usuário"*.
- **RN-END-LAC-02 (Exclusão de endereço)**: não existe `DELETE /enderecos/{id}`, nem regra para reeleger um endereço principal caso o principal seja removido.
- **RN-END-LAC-03 (Validação de CEP e UF)**: não há validação de formato/existência de CEP nem lista válida de UFs brasileiras.
- **RN-END-LAC-04 (Limite de endereços)**: não está definido se um cliente pode cadastrar quantidade ilimitada de endereços.

---

### 3.4 Pedidos e Compras (`RN-PED`)

#### Regras implementadas hoje
- **RN-PED-01 (Criação vinculada ao JWT)**: `POST /pedidos` não aceita `usuarioId` no corpo da requisição; o comprador é sempre o usuário autenticado (`CurrentUserService.getUsuarioAutenticado()`).
- **RN-PED-02 (Pedido mínimo de 1 item)**: não é permitido criar pedido com lista de itens nula ou vazia (`ValidationException` -> `400`).
- **RN-PED-03 (Snapshot de preço unitário e cálculo de total)**: cada `ItemPedido` captura `edicao.getPreco()` no momento da compra e o `valorTotal` do pedido é calculado como o somatório de `precoUnitario * quantidade` de todos os itens.
- **RN-PED-04 (Status inicial)**: todo pedido nasce com `statusPedido = StatusPedido.PENDENTE` e `dataPedido = LocalDateTime.now()`.
- **RN-PED-05 (Isolamento por propriedade / anti-IDOR)**: `GET /pedidos/me` retorna apenas pedidos do comprador autenticado; `GET /pedidos/{id}` bloqueia acesso de terceiros com `403 Forbidden`; `GET /pedidos` é exclusivo para `admin`.

#### Regras ausentes ou ainda não definidas
- **RN-PED-LAC-01 (Validação e baixa de estoque)**: não existe verificação de disponibilidade em `Edicao.estoque`, nem reserva/baixa atômica de estoque na criação do pedido, nem devolução em caso de cancelamento.
- **RN-PED-LAC-02 (Validação de quantidade e preço)**: não há bloqueio para `quantidade <= 0` (ou limite máximo por item) nem proteção contra `preco == null` / `<= 0`.
- **RN-PED-LAC-03 (Endereço de entrega no pedido)**: `Pedido` não referencia qual endereço foi escolhido para entrega (idealmente armazenado como snapshot imutável para não ser alterado se o cliente editar seu endereço posteriormente).
- **RN-PED-LAC-04 (Ciclo de vida e máquina de estados)**: não existem endpoints nem regras de transição válidas entre os estados de `StatusPedido` (ex.: quais transições o cliente pode acionar vs. admin vs. webhook de pagamento; prazo de cancelamento).
- **RN-PED-LAC-05 (Carrinho de compras)**: `CarrinhoRepository` está comentado e `Pedido.tokenSessao` não é utilizado — falta definir se o carrinho viverá no backend (persistido por usuário/sessão) ou no frontend.
- **RN-PED-LAC-06 (Pagamento, frete e cupons)**: não há modelagem de método de pagamento, gateway, cálculo de frete ou descontos.
- **RN-PED-LAC-07 (Visibilidade dos itens no retorno)**: `PedidoResponseDTO` ainda não retorna a lista de itens do pedido (campo comentado).

---

## 4. Resumo de Endpoints e Papéis

| Recurso | Público (`@PermitAll`) | Cliente (`user`) e `admin` | Somente `admin` |
|---|---|---|---|
| `/quadrinhos` | `GET /`, `GET /{id}` | — | `POST /`, `PUT /{id}`, `DELETE /{id}` |
| `/edicoes` | `GET /`, `GET /{id}`, `GET /buscar` | — | `POST /`, `PUT /{id}`, `DELETE /{id}` |
| `/editoras` | `GET /`, `GET /{id}` | — | `POST /`, `PUT /{id}`, `DELETE /{id}` |
| `/colecoes` | `GET /`, `GET /{id}` | — | `POST /`, `PUT /{id}`, `DELETE /{id}` |
| `/quadrinistas` | `GET /`, `GET /{id}` | — | `POST /`, `PUT /{id}`, `DELETE /{id}` |
| `/imagens` | `GET /{nomeArquivo}` | — | — |
| `/usuarios` | `POST /` | `GET /me` | `GET /`, `GET /{id}`, `GET /nome/{nome}`, `GET /login/{login}`, `GET /email/{email}`, `DELETE /{id}` |
| `/enderecos` | — | `GET /me`, `GET /{id}`*, `GET /usuario/{usuarioId}`*, `POST /`, `PUT /{id}`* | `GET /` |
| `/pedidos` | — | `GET /me`, `GET /{id}`*, `POST /` | `GET /` |

*\* Sujeitos à validação de propriedade (ownership / anti-IDOR): `user` só acessa os próprios registros; `admin` possui acesso administrativo.*

---

## 5. Decisões de Produto em Aberto (Para Definir Antes das Próximas Sprints)

1. **Carrinho**: será gerenciado no frontend (enviando itens diretamente no `POST /pedidos`) ou persistido no backend (com suporte a visitante anônimo via `tokenSessao`)?
2. **Estoque**: a baixa de estoque ocorre no `POST /pedidos` (com reserva e expiração automática se não pago) ou apenas na confirmação de pagamento (`PAGO`)?
3. **Cancelamento**: até qual status o próprio cliente pode cancelar um pedido (`PENDENTE` / `AGUARDANDO_PAGAMENTO` / `PAGO`)?
4. **Exclusão de catálogo e contas**: `Usuario`, `Edicao` e `Quadrinho` devem usar **soft delete** (`ativo = false`) para preservar histórico de pedidos antigos?
5. **Relação Editora × Coleção × Edição**: uma `Edicao` pertencente a uma `Colecao` pode ter uma `Editora` diferente da editora da `Colecao`, ou deve herdar/validar a mesma editora?
6. **Wishlist**: prevista como comentário em `classDiagram.plantuml` — entra no escopo do projeto ou será descartada?
