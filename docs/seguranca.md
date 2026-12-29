# Postura de Segurança e Auditoria de Vulnerabilidades — Kuasys

> **Objetivo**: documentar os controles de segurança atualmente ativos na aplicação e catalogar, por severidade, todas as vulnerabilidades e lacunas remanescentes identificadas na análise do código — **sem alterá-las neste momento** — servindo de entrada para a Fase 0 do [Roadmap de Evolução](roadmap-evolucao.md).
>
> *Para detalhes operacionais de configuração do Keycloak e comandos de teste local, consulte [`.agents/KEYCLOAK_SECURITY_CONFIG.md`](../.agents/KEYCLOAK_SECURITY_CONFIG.md).*

---

## 1. Controles de Segurança Atualmente Implementados

1. **Autenticação OIDC com Keycloak (`quarkus-oidc`)**:
   - Validação de Bearer Tokens JWT emitidos pelo realm `kuasys-realm` (`quarkus.oidc.application-type=service`).
2. **Controle de Acesso por Papéis (RBAC) Padronizado**:
   - Roles centralizadas em `br.unitins.security.Roles` (`admin` e `user`) e alinhadas a `Perfil.keycloakRole`.
   - Todas as rotas usam anotações explícitas no nível do método (`jakarta.annotation.security.PermitAll` e `@RolesAllowed`), separando leitura pública do catálogo, operações de cliente (`user`/`admin`) e operações administrativas (`admin`).
3. **Política *Fail-Closed***:
   - `quarkus.security.jaxrs.deny-unannotated-endpoints=true` em `application.properties`, bloqueando automaticamente qualquer novo endpoint criado sem anotação explícita.
4. **Proteção de Propriedade (*Ownership* / Anti-IDOR)**:
   - `CurrentUserService` extrai o `sub` (`keycloakId`) do `JsonWebToken` autenticado para:
     - Derivar o dono em `POST /pedidos`, `POST /enderecos`, `GET /usuarios/me`, `GET /enderecos/me` e `GET /pedidos/me`.
     - Bloquear com `403 Forbidden` tentativas de usuários `user` consultarem ou modificarem endereços ou pedidos de terceiros (`GET /enderecos/{id}`, `PUT /enderecos/{id}`, `GET /enderecos/usuario/{usuarioId}`, `GET /pedidos/{id}`).
5. **Hardening de Fase 0 concluído**:
   - `META-INF/resources/private.pem` e `public.pem` removidos (`SEC-01`).
   - Dependências redundantes removidas do `pom.xml`: `jbcrypt`, `quarkus-smallrye-jwt`, `quarkus-smallrye-jwt-build`, `quarkus-keycloak-authorization` (`SEC-04`).
   - `openapi.yaml` migrado para OAuth2 `authorizationCode` + PKCE sem cadeado global em rotas `@PermitAll` (`SEC-05`).
   - OIDC e Keycloak Admin Client unificados em **1 único client confidencial** (`kuasys-backend-client`, `SEC-06`).
   - `ImagemResource` desativado/removido da API até futura implementação com SeaweedFS (S3) + WebP (`SEC-08`).
   - `log.sql` restrito exclusivamente ao perfil `%dev` (`SEC-10`).
6. **Cobertura Automatizada de Segurança**:
   - 21 testes dedicados de segurança/ownership (`EndpointSecurityTest`, `OwnershipEndpointTest`, `CurrentUserServiceTest`), incluindo verificação de que `/private.pem` e `/public.pem` retornam `404`.

---

## 2. Vulnerabilidades, Riscos e Lacunas Identificadas

| ID | Severidade | Localização | Descrição do Risco | Recomendação Futura |
|---|---|---|---|---|
| **SEC-01** | **CRÍTICA** *(resolvida)* | `src/main/resources/META-INF/resources/private.pem` e `public.pem` | Arquivos removidos na Fase 0 (não são mais servidos via HTTP estático). | Concluído. |
| **SEC-02** | **BAIXA** *(mitigada)* | Histórico Git (commit `f09c4fb` e anteriores em `application.properties` / `KEYCLOAK_SECURITY_CONFIG.md`) | Um `client_secret` hardcoded antigo (`Ma7ZNjU5uc9nqLolt6vIaoSEEfTHqDAK`) permanece no `git log`. O realm/client antigo já foi substituído por um novo, portanto o segredo não tem mais validade operacional. | Apenas considerar limpeza de histórico se o repositório for público e ferramentas de *secret scanning* gerarem alertas. |
| **SEC-03** | **ALTA** | `UsuarioResource.incluir` (`POST /usuarios`) + `UsuarioServiceImpl.create` | Endpoint público (`@PermitAll`) sem Bean Validation, sem integração com `KeycloakService`, sem política de senha forte, sem proteção contra abuso/spam (rate limiting/CAPTCHA) e com risco de enumeração de e-mail/CPF por mensagens de erro detalhadas. | Integrar com `KeycloakService`, validar todos os campos, aplicar rate limiting e retornar mensagens genéricas onde aplicável. |
| **SEC-04** | **ALTA** *(resolvida)* | `pom.xml` | Dependências redundantes (`jbcrypt`, `quarkus-smallrye-jwt`, `quarkus-smallrye-jwt-build`, `quarkus-keycloak-authorization`) removidas na Fase 0. | Concluído. |
| **SEC-05** | **ALTA** *(resolvida)* | `src/main/resources/openapi.yaml` | Migrado na Fase 0 para `authorizationCode` (+ PKCE em `%dev`), sem cadeado global em rotas `@PermitAll`. | Concluído. |
| **SEC-06** | **MÉDIA** *(resolvida)* | `src/main/resources/application.properties` | OIDC e Admin Client unificados na Fase 0 em 1 único client confidencial (`kuasys-backend-client`). | Concluído. |
| **SEC-07** | **MÉDIA** | `src/main/resources/application.properties` | Não há configuração explícita de **CORS** (`quarkus.http.cors.*`), **headers de segurança HTTP** (CSP, `X-Content-Type-Options`, `X-Frame-Options`, HSTS em produção) nem **rate limiting**. | Definir origens CORS explícitas por perfil, adicionar filtros/headers de segurança e rate limiting (na borda/proxy reverso ou via extensão). |
| **SEC-08** | **MÉDIA** *(resolvida)* | `ImagemResource.java` | `ImagemResource` desativado/removido da API na Fase 0; mídia será reintroduzida futuramente com **SeaweedFS (S3) + WebP**. | Concluído. |
| **SEC-09** | **MÉDIA** | `UsuarioServiceImpl.delete` | Exclui o registro no banco sem revogar/desabilitar a conta no Keycloak. | Sincronizar desativação/exclusão com `KeycloakService` (e revogar sessões ativas no Keycloak). |
| **SEC-10** | **BAIXA** *(resolvida)* | `src/main/resources/application.properties` | Restrito na Fase 0 para `%dev.quarkus.hibernate-orm.log.sql=true`. | Concluído. |

---

## 3. Arquitetura Alvo com o Frontend (BFF — Backend-for-Frontend)

Para a futura integração com o frontend, a arquitetura definida utiliza **1 único client confidencial** no Keycloak (`kuasys-backend-client`) com o backend atuando como intermediário (**BFF**):

- **Keycloak (`kuasys-backend-client`)**: `Client authentication = ON`, `Standard flow = ON` (Authorization Code + PKCE) e `Service accounts roles = ON` (para operações do `KeycloakServiceImpl`).
- **Quarkus OIDC**: migrar futuramente de `quarkus.oidc.application-type=service` para **`quarkus.oidc.application-type=hybrid`**, permitindo:
  - Autenticação via **cookie criptografado (`HttpOnly`, `SameSite`, `Secure`)** para o frontend web (tokens nunca expostos ao JavaScript/navegador).
  - Autenticação via **`Authorization: Bearer <JWT>`** preservada para clientes de API (Swagger, cURL, mobile).

---

## 4. Checklist Rápido de Hardening Pré-Produção

- [x] Remover `META-INF/resources/private.pem` e `public.pem`.
- [x] Desativar/remover `ImagemResource` da API até a introdução do SeaweedFS (S3).
- [x] Limpar dependências de segurança não usadas no `pom.xml`.
- [x] Alinhar `quarkus.keycloak.admin-client.client-id=kuasys-backend-client` (client confidencial único).
- [x] Substituir OAuth2 `password` flow no `openapi.yaml` por Authorization Code + PKCE.
- [x] Restringir `log.sql` apenas ao perfil `%dev`.
- [ ] Configurar CORS restrito, headers de segurança HTTP e rate limiting.
- [ ] Integrar e endurecer `POST /usuarios` (Bean Validation + Keycloak + proteção contra abuso).
- [ ] Garantir HTTPS/TLS (`tls.verification=required` fora de `%dev`).
