# Configuração Keycloak e Segurança com Roles

> **Nota**: para a visão completa da postura de segurança e auditoria de vulnerabilidades remanescentes, consulte [`docs/seguranca.md`](../docs/seguranca.md).

## Arquitetura de Autorização

O backend **Kuasys** usa **Quarkus 3 (`quarkus-oidc` + `quarkus-security`)** com validação de tokens JWT emitidos pelo Keycloak (`kuasys-realm`) e política **fail-closed** (`quarkus.security.jaxrs.deny-unannotated-endpoints=true`): qualquer endpoint Jakarta REST que não possua anotação explícita de segurança é bloqueado por padrão (`401`/`403`).

### 1. Anotações e Imports Corretos (Quarkus 3)

No Quarkus 3, as anotações padrão de segurança vêm de `jakarta.annotation.security` (e `@Authenticated` de `io.quarkus.security`):

```java
import br.unitins.security.Roles;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import io.quarkus.security.Authenticated; // quando necessário exigir apenas autenticação sem role específica
```

> **Atenção:** declare `@PermitAll` sempre no **método** (nunca na classe) para que novos endpoints criados sem anotação continuem protegidos pelo `deny-unannotated-endpoints=true`.

### 2. Roles Padronizadas no Keycloak

As constantes ficam centralizadas em `br.unitins.security.Roles` e mapeadas em `br.unitins.model.enums.Perfil`:

- **`admin`** (`Roles.ADMIN`): gestão administrativa (criação, edição e exclusão de catálogo, gestão de usuários e listagem global de endereços/pedidos) e acesso às operações de cliente.
- **`user`** (`Roles.USER`): operações de cliente autenticado (consulta do próprio perfil, criação/consulta de pedidos e gestão de endereços próprios).

### 3. Matriz de Permissões dos Endpoints

| Resource | Endpoints Públicos (`@PermitAll`) | Endpoints `user` + `admin` (`@RolesAllowed({Roles.USER, Roles.ADMIN})`) | Endpoints Apenas `admin` (`@RolesAllowed(Roles.ADMIN)`) |
|---|---|---|---|
| `QuadrinhoResource` (`/quadrinhos`) | `GET /`, `GET /{id}` | — | `POST /`, `PUT /{id}`, `DELETE /{id}` |
| `EdicaoResource` (`/edicoes`) | `GET /`, `GET /{id}`, `GET /buscar` | — | `POST /`, `PUT /{id}`, `DELETE /{id}` |
| `EditoraResource` (`/editoras`) | `GET /`, `GET /{id}` | — | `POST /`, `PUT /{id}`, `DELETE /{id}` |
| `ColecaoResource` (`/colecoes`) | `GET /`, `GET /{id}` | — | `POST /`, `PUT /{id}`, `DELETE /{id}` |
| `QuadrinistaResource` (`/quadrinistas`) | `GET /`, `GET /{id}` | — | `POST /`, `PUT /{id}`, `DELETE /{id}` |
| `CreditoResource` (`/creditos`) | `GET /`, `GET /{id}`, `GET /quadrinho/{quadrinhoId}`, `GET /quadrinista/{quadrinistaId}`, `GET /funcao/{funcao}` | — | `POST /`, `PUT /{id}`, `DELETE /{id}` |
| `UsuarioResource` (`/usuarios`) | `POST /` (autocadastro) | `GET /me` | `GET /`, `GET /{id}`, `GET /nome/{nome}`, `GET /email/{email}`, `DELETE /{id}` |
| `EnderecoResource` (`/enderecos`) | — | `GET /me`, `GET /{id}`, `GET /usuario/{usuarioId}`, `POST /`, `PUT /{id}`, `PATCH /{id}/principal`, `DELETE /{id}` *(com ownership)* | `GET /` |
| `PedidoResource` (`/pedidos`) | — | `GET /me`, `GET /{id}`, `POST /`, `PATCH /{id}/cancelar` *(com ownership)* | `GET /`, `PATCH /{id}/status` |
| `CarrinhoResource` (`/carrinho`) | — | `GET /`, `POST /itens`, `PUT /itens/{edicaoId}`, `DELETE /itens/{edicaoId}`, `DELETE /`, `POST /checkout` *(escopo JWT)* | — |

### 4. Configuração em `application.properties`

```properties
# Autenticação OIDC com Keycloak
quarkus.oidc.auth-server-url=http://localhost:8080/realms/kuasys-realm
quarkus.oidc.client-id=kuasys-backend-client
quarkus.oidc.credentials.secret=${KEYCLOAK_CLIENT_SECRET}
quarkus.oidc.application-type=service
%dev.quarkus.oidc.tls.verification=none

# Autorização de endpoints (fail-closed)
quarkus.security.jaxrs.deny-unannotated-endpoints=true

# Administração de usuários no Keycloak
quarkus.keycloak.admin-client.server-url=http://localhost:8080
quarkus.keycloak.admin-client.realm=kuasys-realm
quarkus.keycloak.admin-client.client-id=kuasys-backend-client
quarkus.keycloak.admin-client.client-secret=${KEYCLOAK_CLIENT_SECRET}
quarkus.keycloak.admin-client.grant-type=client-credentials
%dev.quarkus.swagger-ui.oauth-use-pkce-with-authorization-code-grant=true
%dev.quarkus.swagger-ui.oauth-client-id=kuasys-backend-client
```

Por padrão, o `quarkus-oidc` extrai as roles do access token a partir de `realm_access.roles` e `resource_access.<client-id>.roles`.

> **Arquitetura com Frontend (BFF)**: OIDC e Admin Client estão unificados em **1 único client confidencial** (`kuasys-backend-client`, com *Service Accounts* e *Standard Flow* habilitados). Ao integrar o frontend, o backend atuará como **BFF** migrando `quarkus.oidc.application-type` para `hybrid` (cookie `HttpOnly` para o navegador + Bearer JWT para clientes API).

## Fluxo de Autenticação e Autorização

1. O cliente envia a requisição com `Authorization: Bearer <JWT>` emitido pelo Keycloak (`kuasys-realm`).
2. O Quarkus valida assinatura, emissor e expiração do token.
3. As roles (`admin`, `user`) são extraídas do token JWT.
4. O Quarkus verifica `@PermitAll` ou `@RolesAllowed(...)` no método chamado.
5. Requisições sem token para rotas protegidas recebem **`401 Unauthorized`**; usuários autenticados sem a role exigida recebem **`403 Forbidden`**.

## Como Configurar Roles no Keycloak

1. Acesse o Keycloak Admin Console (`http://localhost:8080/`).
2. Selecione o realm **`kuasys-realm`**.
3. Em **Realm roles**, crie as roles `admin` e `user` (em minúsculas).
4. Atribua a role correspondente a cada usuário em **Users → Role mapping**.

## Testando com cURL

```bash
# Obter token de acesso do Keycloak (substitua as variáveis pelos valores do seu ambiente)
TOKEN=$(curl -s -X POST http://localhost:8080/realms/kuasys-realm/protocol/openid-connect/token \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "client_id=kuasys-backend-client" \
  -d "client_secret=${KEYCLOAK_CLIENT_SECRET}" \
  -d "username=usuario@email.com" \
  -d "password=sua-senha" \
  -d "grant_type=password" | jq -r '.access_token')

# Endpoint público (não precisa de token)
curl http://localhost:8081/quadrinhos

# Endpoint protegido (exige Bearer Token com a role adequada)
curl -H "Authorization: Bearer $TOKEN" http://localhost:8081/usuarios
```

## Validação de Propriedade (*Ownership* / Anti-IDOR)

Além do controle por roles (`@RolesAllowed`), o serviço `br.unitins.security.CurrentUserService` extrai o `sub` (`keycloakId`) do token JWT autenticado para impedir acesso indevido a recursos de terceiros:

- **Criação derivada do token**: `POST /pedidos` e `POST /enderecos` não aceitam `usuarioId` no payload — o registro é sempre vinculado ao usuário autenticado via `UsuarioRepository.findByKeycloakId(sub)`.
- **Rotas `/me`**: `GET /usuarios/me`, `GET /enderecos/me` e `GET /pedidos/me` retornam exclusivamente os dados do usuário autenticado.
- **Proteção de operações por ID**: em `GET /enderecos/{id}`, `PUT /enderecos/{id}`, `GET /enderecos/usuario/{usuarioId}` e `GET /pedidos/{id}`, usuários com role `user` recebem **`403 Forbidden`** ao tentar acessar ou modificar recursos pertencentes a outro usuário; usuários com role `admin` mantêm acesso administrativo.
