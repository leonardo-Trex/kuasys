# Regras de Negócio — Kuasys

> **Propósito deste documento**: consolidar o modelo de domínio e as regras de negócio oficiais do e-commerce **Kuasys**, distinguindo com clareza o status de cada regra:
> - **Implementada**: já ativa no código atual.
> - **Definida (a implementar)**: regra de negócio fechada, pendente de desenvolvimento conforme [Roadmap de Evolução](roadmap-evolucao.md).
> - **Em aberto**: decisão de produto adiada para revisão futura.

---

## 1. Visão Geral do Domínio

O **Kuasys** é uma API REST de e-commerce especializado em quadrinhos (HQs), construída em **Quarkus 3 / Java 25** com persistência em PostgreSQL e gestão de identidade via Keycloak.

O sistema organiza-se em cinco subdomínios principais:
1. **Regras Transversais**: ciclo de vida de registros (soft delete global), auditoria básica e controle de concorrência.
2. **Catálogo Editorial**: `Quadrinho`, `Quadrinista`, `Credito`, `Editora`, `Colecao`, `Produto` / `Edicao` e mídia (`ImagemResource`).
3. **Contas de Usuário**: `Usuario` (espelhado com `keycloak_id`) e `Perfil` (mapeado para roles no Keycloak).
4. **Endereços de Entrega**: `Endereco` vinculado a `Usuario`.
5. **Carrinho e Pedidos**: `Carrinho` (autenticado), `Pedido`, `ItemPedido` e `StatusPedido`.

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
| `FuncaoCredito` *(a implementar)* | `1: Roteirista`, `2: Desenhista`, `3: Arte-finalista`, `4: Colorista`, `5: Letrista`, `6: Capista`, `7: Tradutor` | Substituirá o campo texto livre `Credito.funcao`. |

---

## 3. Regras de Negócio por Contexto

### 3.1 Regras Transversais (`RN-GER`)

| Código | Status | Regra |
|---|---|---|
| **RN-GER-01** | **Backlog futuro** | **Soft delete global em todos os CRUDs**: futuramente todas as entidades herdarão `ativo` (padrão `true`) em `BaseEntity`, migrando operações `DELETE` para inativação lógica (`ativo = false`) com filtro automático de ativos nas consultas padrão (além da definição futura de consulta/reativação pelo `admin`). |
| **RN-GER-02** | **Definida (a implementar)** | **Controle de concorrência otimista**: `BaseEntity` deve possuir `@Version` para evitar sobrescrita concorrente (*lost updates*), especialmente na atualização de estoque e pedidos. |
| **RN-GER-03** | **Definida (a implementar)** | **Validação obrigatória de entrada**: todos os DTOs de entrada devem validar obrigatoriedade, formatos (CPF, CNPJ, CEP, ISBN, e-mail) e limites numéricos (preços e quantidades positivos, estoque não negativo) via Bean Validation, retornando erros padronizados em `ProblemDetail` (RFC 7807). |

---

### 3.2 Catálogo Editorial (`RN-CAT`)

| Código | Status | Regra |
|---|---|---|
| **RN-CAT-01** | **Implementada** | **Acesso público de leitura**: qualquer visitante (mesmo sem autenticação) pode listar e consultar quadrinhos, edições (incluindo busca por nome), editoras, coleções, quadrinistas e baixar imagens de capa (`@PermitAll`). |
| **RN-CAT-02** | **Implementada** | **Gestão exclusiva de administradores**: criar, alterar e inativar qualquer entidade do catálogo (`/quadrinhos`, `/edicoes`, `/editoras`, `/colecoes`, `/quadrinistas`, `/creditos`) exige role `admin`. |
| **RN-CAT-03** | **Implementada** | **Hierarquia de Produto**: `Produto` utiliza herança `SINGLE_TABLE` (`tb_produto`) com discriminador `tipo_produto`, sendo `Edicao` o único tipo concreto atual (`EDICAO`). |
| **RN-CAT-04** | **Implementada** | **Unicidade de ISBN**: `Edicao.isbn` possui restrição `UNIQUE` e `NOT NULL` em banco (`length = 20`). |
| **RN-CAT-05** | **Desativada na Fase 0** | **Entrega local de imagens (`ImagemResource`)**: removida da API na Fase 0 até a adoção do SeaweedFS (S3) + WebP em fase futura (`RN-CAT-12`). |
| **RN-CAT-06** | **Implementada** | **Encapsulamento de coleções de domínio**: listas de agregados (`Colecao.edicoes`, `Editora.colecoes`, `Quadrinho.edicoes`, `Quadrinho.creditos`) são expostas somente leitura (`Collections.unmodifiableList`) com métodos `add*`/`remove*` que sincronizam os dois lados do relacionamento. |
| **RN-CAT-07** | **Definida (a implementar)** | **Consistência `Edicao` × `Colecao` × `Editora`**: o vínculo de `Edicao` com `Colecao` é **opcional** (permitindo edições avulsas / *one-shots*). Quando `colecao` é informada, `edicao.editora` **deve obrigatoriamente coincidir** com `colecao.editora`. |
| **RN-CAT-08** | **Definida (a implementar)** | **Módulo de Créditos Autorais**: `Credito` vincula `Quadrinho` e `Quadrinista` usando o enum `FuncaoCredito` (`ROTEIRISTA`, `DESENHISTA`, `ARTE_FINALISTA`, `COLORISTA`, `LETRISTA`, `CAPISTA`, `TRADUTOR`), com CRUD administrativo (`admin`) e consulta pública (`@PermitAll`). |
| **RN-CAT-09** | **Implementada** | **Exposição de vitrine em `Edicao`**: `EdicaoResponseDTO` expõe `estoque` e `TipoCapa` tipado, `PUT /edicoes/{id}` atualiza `estoque` e valida todas as FKs. `nomeImagem` foi removido na Fase 1B até a adoção do ID de imagem via SeaweedFS (`RN-CAT-12`). |
| **RN-CAT-10** | **Implementada** | **Datas de publicação em `Colecao`**: quando `dataFimPublicacao` é informada, não pode ser anterior a `dataInicioPublicacao`; `completa` é derivado de `dataFimPublicacao != null` e exposto em `ColecaoResponseDTO` junto com `editora`. |
| **RN-CAT-11** | **Definida (a implementar)** | **Validação e unicidade de CNPJ**: `Editora.cnpj` deve ser validado e único entre editoras ativas. |
| **RN-CAT-12** | **Backlog futuro** | **Módulo de imagens (SeaweedFS S3 + WebP)**: o `ImagemResource` local foi desativado na Fase 0 e `nomeImagem` foi removido na Fase 1B. Em fase futura, as capas serão armazenadas em um container S3 local (**SeaweedFS**) no Docker, recebendo imagens convertidas para **WebP** pelo frontend e salvando apenas o **ID/chave da imagem** retornado pelo S3 no `Produto`. |

---

### 3.3 Usuários e Contas (`RN-USR`)

| Código | Status | Regra |
|---|---|---|
| **RN-USR-01** | **Implementada** | **Identidade federada no Keycloak**: `Usuario` vincula-se ao Keycloak pela coluna `keycloak_id` (`UNIQUE`, `NOT NULL`), correspondendo ao claim `sub` do token JWT. |
| **RN-USR-02** | **Implementada** | **Unicidade cadastral**: `email` e `cpf` são únicos e obrigatórios na tabela `tb_usuario`. |
| **RN-USR-03** | **Implementada** | **Estado inicial**: todo usuário nasce com `ativo = true` (a ser unificado em `BaseEntity.ativo`). |
| **RN-USR-04** | **Implementada** | **Autoconsulta de perfil**: usuários autenticados (`user` ou `admin`) podem consultar seus próprios dados via `GET /usuarios/me`. |
| **RN-USR-05** | **Implementada** | **Gestão administrativa**: listagens, buscas por ID/nome/e-mail e inativação de usuários são restritas a `admin`. *(O endpoint `GET /usuarios/login/{login}` será removido — o login no Keycloak já é o próprio `email`, coberto por `GET /usuarios/email/{email}`.)* |
| **RN-USR-06** | **Implementada (parcial)** | **Autocadastro sincronizado**: `POST /usuarios` (`@PermitAll`) deve criar o usuário no Keycloak com role `user` (`Perfil.USUARIO`) via `KeycloakService`, persistir o `keycloakId` retornado na `tb_usuario` e aplicar rollback compensatório no Keycloak caso a persistência local falhe. *(Atualmente desconectado do `KeycloakService` — ver `BUG-02`.)* |
| **RN-USR-07** | **Backlog futuro** | **Inativação sincronizada (soft delete)**: quando o soft delete global (`RN-GER-01`) for implementado, `DELETE /usuarios/{id}` passará a inativar (`ativo = false`) na base local e **desabilitar o usuário no Keycloak** (em vez de exclusão física sincronizada, ativa desde a Fase 1A). |
| **RN-USR-08** | **Em aberto** | **Autoedição de perfil (`PUT /usuarios/me`)**: escopo de campos editáveis pelo próprio cliente será definido em etapa futura. |

---

### 3.4 Endereços de Entrega (`RN-END`)

| Código | Status | Regra |
|---|---|---|
| **RN-END-01** | **Implementada** | **Propriedade estrita / anti-IDOR**: um usuário `user` só pode criar endereços para si mesmo (`POST /enderecos`), listar os próprios (`GET /enderecos/me` ou `GET /enderecos/usuario/{proprioId}`), consultar (`GET /enderecos/{id}`) e alterar (`PUT /enderecos/{id}`) endereços que lhe pertencem. Acessos a endereços de terceiros retornam `403 Forbidden`. |
| **RN-END-02** | **Implementada** | **Acesso administrativo**: `admin` pode listar todos os endereços (`GET /enderecos`) e consultar/atualizar endereços de qualquer usuário para suporte. |
| **RN-END-03** | **Implementada** | **Definição inicial de endereço principal**: ao criar um endereço via `POST /enderecos`, se o usuário ainda não possui endereços ativos, o novo endereço nasce com `principal = true`; nos cadastros seguintes, nasce com `principal = false`. |
| **RN-END-04** | **Implementada** | **Obrigatoriedade de campos**: `logradouro`, `numero`, `bairro`, `cidade`, `estado` (UF de 2 caracteres), `cep`, `principal` e `usuario` são obrigatórios (`complemento` é opcional). |
| **RN-END-05** | **Definida (a implementar)** | **Invariante de endereço principal único**: o cliente pode trocar o endereço principal (ex.: `PATCH /enderecos/{id}/principal`), desativando automaticamente o flag `principal` do anterior para manter exatamente um principal ativo. `EnderecoResponseDTO` deve expor `principal`. |
| **RN-END-06** | **Definida (a implementar)** | **Exclusão de endereço (`DELETE /enderecos/{id}`)**: permite remover um endereço próprio (com ownership; migrará para soft delete quando `RN-GER-01` for adotada). Se o endereço removido era o principal e existirem outros endereços, outro endereço deve ser promovido a principal. |

---

### 3.5 Carrinho de Compras (`RN-CAR`)

| Código | Status | Regra |
|---|---|---|
| **RN-CAR-01** | **Definida (a implementar)** | **Carrinho persistente e multi-dispositivo no Redis (`/carrinho`)**: o carrinho é armazenado no **Redis** (com persistência em disco via AOF/RDB) exclusivamente para usuários autenticados (`user` e `admin`), indexado pela identidade do usuário do JWT (ex.: chave `carrinho:{keycloakId}`). Qualquer alteração feita em um dispositivo (ex.: PC) fica imediatamente sincronizada e disponível em outros dispositivos (ex.: celular). Não haverá carrinho anônimo por `tokenSessao` (campo `Pedido.tokenSessao` será removido). |
| **RN-CAR-02** | **Definida (a implementar)** | **Itens do carrinho e consistência com o catálogo**: permite adicionar `Edicao` (somando quantidade se o item já estiver no carrinho), atualizar quantidade (`> 0`), remover item e limpar o carrinho. O Redis armazena apenas referências e quantidades (`edicaoId` + `quantidade`), enquanto **preço vigente, disponibilidade e status `ativo` são sempre consultados no PostgreSQL** na leitura e no checkout (evitando divergência de preços em cache). |
| **RN-CAR-03** | **Definida (a implementar)** | **Política de retenção (TTL de 30 dias)**: o carrinho deve sobreviver a reinicializações do Redis (persistência AOF/RDB habilitada) e possui **TTL de 30 dias** de inatividade, renovado automaticamente a cada interação do usuário (adicionar, atualizar ou remover item). |
| **RN-CAR-04** | **Definida (a implementar)** | **Conversão em pedido (checkout)**: ao finalizar o carrinho, seus itens são convertidos em um `Pedido` persistido no PostgreSQL (aplicando todas as regras de `RN-PED`, incluindo snapshot de endereço e baixa de estoque) e a chave do carrinho no Redis é removida após a confirmação da transação. |

---

### 3.6 Pedidos e Compras (`RN-PED`)

| Código | Status | Regra |
|---|---|---|
| **RN-PED-01** | **Implementada** | **Criação vinculada ao JWT**: `POST /pedidos` não aceita `usuarioId` no payload; o comprador é sempre o usuário autenticado (`CurrentUserService.getUsuarioAutenticado()`). |
| **RN-PED-02** | **Implementada** | **Pedido mínimo de 1 item**: não é permitido criar pedido com lista de itens nula ou vazia (`ValidationException` -> `400`). |
| **RN-PED-03** | **Implementada** | **Snapshot de preço unitário e cálculo de total**: cada `ItemPedido` captura `edicao.getPreco()` vigente no momento da compra e `valorTotal` é calculado como o somatório de `precoUnitario * quantidade`. |
| **RN-PED-04** | **Implementada** | **Status inicial**: todo pedido nasce com `statusPedido = StatusPedido.PENDENTE` e `dataPedido = LocalDateTime.now()`. |
| **RN-PED-05** | **Implementada** | **Isolamento por propriedade / anti-IDOR**: `GET /pedidos/me` retorna apenas pedidos do comprador autenticado; `GET /pedidos/{id}` bloqueia terceiros com `403 Forbidden`; `GET /pedidos` é exclusivo para `admin`. |
| **RN-PED-06** | **Definida (a implementar)** | **Baixa imediata, expiração automática e estorno de estoque**: no `POST /pedidos`, validar que `quantidade > 0`, que a `Edicao` está ativa e que `edicao.estoque >= quantidade`, **decrementando `estoque` imediatamente na mesma transação** (protegido por `@Version`). Pedidos que permanecerem em `PENDENTE` ou `AGUARDANDO_PAGAMENTO` por mais de **24 horas** são cancelados automaticamente por job agendado (`quarkus-scheduler`). Em qualquer cancelamento (manual ou automático), as quantidades dos itens são **estornadas automaticamente** ao estoque. |
| **RN-PED-07** | **Definida (a implementar)** | **Snapshot imutável de endereço de entrega**: o cliente deve informar um `enderecoId` no `POST /pedidos` (validando que o endereço existe, está ativo e pertence ao usuário autenticado). O `Pedido` copia os campos do endereço (`logradouro`, `numero`, `complemento`, `bairro`, `cidade`, `estado`, `cep`) como **snapshot imutável**, garantindo que alterações ou inativações futuras em `tb_endereco` não alterem pedidos já realizados. |
| **RN-PED-08** | **Definida (a implementar)** | **Máquina de estados e permissões de transição (`StatusPedido`)**: no MVP atual (sem gateway externo), o avanço de pagamento/envio/entrega é feito manualmente pelo `admin`. Cliente (`user`) pode cancelar o próprio pedido **apenas** em `PENDENTE` ou `AGUARDANDO_PAGAMENTO`; `admin` pode avançar o fluxo operacional e cancelar qualquer pedido **antes de `ENTREGUE`**. `ENTREGUE` e `CANCELADO` são estados terminais. |
| **RN-PED-09** | **Implementada (parcial)** | **Detalhamento completo na resposta**: `PedidoResponseDTO` já retorna `usuarioId` como `Long`, `StatusPedido` tipado e os itens comprados (`List<ItemPedidoResponseDTO>`). Na Fase 2, incluirá também o snapshot do endereço de entrega. |

#### Máquina de Estados do Pedido (`RN-PED-08`)

```mermaid
stateDiagram-v2
    [*] --> PENDENTE : POST /pedidos (baixa estoque)
    PENDENTE --> AGUARDANDO_PAGAMENTO : admin / checkout
    PENDENTE --> CANCELADO : user, admin ou job 24h (estorna estoque)
    AGUARDANDO_PAGAMENTO --> PAGO : admin (MVP sem gateway)
    AGUARDANDO_PAGAMENTO --> CANCELADO : user, admin ou job 24h (estorna estoque)
    PAGO --> ENVIADO : admin
    PAGO --> CANCELADO : admin (estorna estoque)
    ENVIADO --> ENTREGUE : admin
    ENVIADO --> CANCELADO : admin (estorna estoque)
    ENTREGUE --> [*]
    CANCELADO --> [*]
```

---

## 4. Resumo de Endpoints Atuais e Papéis

| Recurso | Público (`@PermitAll`) | Cliente (`user`) e `admin` | Somente `admin` |
|---|---|---|---|
| `/quadrinhos` | `GET /`, `GET /{id}` | — | `POST /`, `PUT /{id}`, `DELETE /{id}` |
| `/edicoes` | `GET /`, `GET /{id}`, `GET /buscar` | — | `POST /`, `PUT /{id}`, `DELETE /{id}` |
| `/editoras` | `GET /`, `GET /{id}` | — | `POST /`, `PUT /{id}`, `DELETE /{id}` |
| `/colecoes` | `GET /`, `GET /{id}` | — | `POST /`, `PUT /{id}`, `DELETE /{id}` |
| `/quadrinistas` | `GET /`, `GET /{id}` | — | `POST /`, `PUT /{id}`, `DELETE /{id}` |
| `/usuarios` | `POST /` | `GET /me` | `GET /`, `GET /{id}`, `GET /nome/{nome}`, `GET /login/{login}`, `GET /email/{email}`, `DELETE /{id}` |
| `/enderecos` | — | `GET /me`, `GET /{id}`*, `GET /usuario/{usuarioId}`*, `POST /`, `PUT /{id}`* | `GET /` |
| `/pedidos` | — | `GET /me`, `GET /{id}`*, `POST /` | `GET /` |

*\* Sujeitos à validação de propriedade (ownership / anti-IDOR): `user` só acessa os próprios registros; `admin` possui acesso administrativo.*

---

## 5. Decisões em Aberto / Backlog Futuro

- **Soft delete global em todos os CRUDs (`RN-GER-01`)**: registrado para implementação futura em todas as entidades via `BaseEntity.ativo`, incluindo inativação sincronizada no Keycloak (`RN-USR-07`) e definição de consulta/reativação de inativos pelo `admin`.
- **Autoedição de perfil (`PUT /usuarios/me`)**: adiada para revisão futura (quais campos o próprio cliente poderá editar e eventual sincronização de e-mail com o Keycloak).
- **Armazenamento S3 com SeaweedFS + WebP**: implementação futura no Docker Compose + frontend convertendo uploads para WebP (deixando a abstração `ImagemStorageService` pavimentada).
- **Pagamento real, frete e cupons**: fora do MVP atual (status `PAGO`/`ENVIADO` gerenciados pelo `admin`); gateway de pagamento, cálculo de frete e descontos ficam no backlog futuro.
- **Wishlist**: fora do escopo atual, reservada para backlog futuro.
