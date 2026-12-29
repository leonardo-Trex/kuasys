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
5. **Proteção Básica em Download de Imagens (`ImagemResource`)**:
   - Normalização de caminho (`normalize()`) + verificação `startsWith(DIRETORIO_SEGURO)` contra *Directory Traversal* básico.
   - Validação de MIME type via `Files.probeContentType` exigindo prefixo `image/`.
6. **Cobertura Automatizada de Segurança**:
   - 21 testes dedicados de segurança/ownership (`EndpointSecurityTest`, `OwnershipEndpointTest`, `CurrentUserServiceTest`) rodando em `./mvnw test`.

---

## 2. Vulnerabilidades, Riscos e Lacunas Identificadas

| ID | Severidade | Localização | Descrição do Risco | Recomendação Futura |
|---|---|---|---|---|
| **SEC-01** | **CRÍTICA** | `src/main/resources/META-INF/resources/private.pem` e `public.pem` | No Quarkus, todo arquivo dentro de `META-INF/resources/` é servido **publicamente como recurso estático HTTP** (ex.: `GET /private.pem`). Além disso, a chave privada está commitada no repositório Git. | Remover ambos os arquivos imediatamente (se não forem usados pelo Keycloak/OIDC), revogar/substituir qualquer chave comprometida e limpar do histórico do Git caso tenham sido usadas em qualquer ambiente real. |
| **SEC-02** | **ALTA** | Histórico Git (commit `f09c4fb` e anteriores em `application.properties` / `KEYCLOAK_SECURITY_CONFIG.md`) | Um `client_secret` hardcoded antigo (`Ma7ZNjU5uc9nqLolt6vIaoSEEfTHqDAK`) permanece acessível via `git log`. | Rotacionar o secret no Keycloak caso o client correspondente ainda exista e considerar limpeza de histórico se o repositório for público. |
| **SEC-03** | **ALTA** | `UsuarioResource.incluir` (`POST /usuarios`) + `UsuarioServiceImpl.create` | Endpoint público (`@PermitAll`) sem Bean Validation, sem integração com `KeycloakService`, sem política de senha forte, sem proteção contra abuso/spam (rate limiting/CAPTCHA) e com risco de enumeração de e-mail/CPF por mensagens de erro detalhadas. | Integrar com `KeycloakService`, validar todos os campos, aplicar rate limiting e retornar mensagens genéricas onde aplicável. |
| **SEC-04** | **ALTA** | `pom.xml` (linhas 90-116) | Coexistência de múltiplas bibliotecas de segurança redundantes/não utilizadas: `org.mindrot:jbcrypt` (sem uso), `quarkus-smallrye-jwt` + `quarkus-smallrye-jwt-build` junto com `quarkus-oidc` e `quarkus-keycloak-authorization` (que não está habilitada). Em dev/test o `SmallryeJwtDevModeProcessor` gera inclusive um par de chaves em memória. | Remover dependências não utilizadas (`jbcrypt`, `quarkus-keycloak-authorization` se não usar policy enforcer, e revisar se `smallrye-jwt` pode ser substituído ou mantido apenas pela API de `JsonWebToken` já trazida pelo `quarkus-oidc`). |
| **SEC-05** | **ALTA** | `src/main/resources/openapi.yaml` | Configura OAuth2 com fluxo `password` (ROPC — *Resource Owner Password Credentials*), deprecado no OAuth 2.1 por expor credenciais do usuário ao cliente, e aplica o cadeado `security` globalmente até em rotas `@PermitAll`. | Migrar o fluxo interativo do Swagger UI para `authorizationCode` + PKCE e refletir corretamente rotas públicas vs. protegidas no OpenAPI. |
| **SEC-06** | **MÉDIA** | `src/main/resources/application.properties` (linhas 25-39) | Dois clients diferentes do Keycloak (`quarkus.oidc.client-id=kuasys-backend-client` e `quarkus.keycloak.admin-client.client-id=kuasys-client`) compartilham a mesma variável `${KEYCLOAK_CLIENT_SECRET}`. | Separar em variáveis de ambiente distintas (ex.: `KEYCLOAK_BACKEND_CLIENT_SECRET` e `KEYCLOAK_ADMIN_CLIENT_SECRET`) seguindo o princípio do menor privilégio. |
| **SEC-07** | **MÉDIA** | `src/main/resources/application.properties` | Não há configuração explícita de **CORS** (`quarkus.http.cors.*`), **headers de segurança HTTP** (CSP, `X-Content-Type-Options`, `X-Frame-Options`, HSTS em produção) nem **rate limiting**. | Definir origens CORS explícitas por perfil, adicionar filtros/headers de segurança e rate limiting (na borda/proxy reverso ou via extensão). |
| **SEC-08** | **MÉDIA** | `ImagemResource.java` (linhas 18-55) | Usa `Path.normalize()` sem resolver links simbólicos (`toRealPath()` / `Files.isSymbolicLink`), permitindo potencial escape caso exista symlink dentro do diretório de imagens; além disso, o diretório é hardcoded em `${user.home}/kuasys/imagens`. | Externalizar o diretório via `@ConfigProperty`, rejeitar symlinks ou validar `toRealPath().startsWith(DIRETORIO_SEGURO.toRealPath())` e restringir o nome de arquivo a regex segura (`^[a-zA-Z0-9._-]+$`). |
| **SEC-09** | **MÉDIA** | `UsuarioServiceImpl.delete` | Exclui o registro no banco sem revogar/desabilitar a conta no Keycloak. | Sincronizar desativação/exclusão com `KeycloakService` (e revogar sessões ativas no Keycloak). |
| **SEC-10** | **BAIXA** | `src/main/resources/application.properties` (linha 13) | `quarkus.hibernate-orm.log.sql=true` está habilitado em todos os perfis, inclusive `%prod`. | Restringir para `%dev.quarkus.hibernate-orm.log.sql=true` evitando vazamento de estrutura de consultas e degradação de performance em produção. |

---

## 3. Checklist Rápido de Hardening Pré-Produção

- [ ] Remover `META-INF/resources/private.pem` e `public.pem` e rotacionar chaves/segredos expostos no Git.
- [ ] Limpar dependências de segurança não usadas no `pom.xml`.
- [ ] Separar secrets dos clients Keycloak (`oidc` vs. `admin-client`) e garantir HTTPS/TLS (`tls.verification=required` fora de `%dev`).
- [ ] Configurar CORS restrito, headers de segurança HTTP e rate limiting.
- [ ] Substituir OAuth2 `password` flow no `openapi.yaml` por Authorization Code + PKCE.
- [ ] Integrar e endurecer `POST /usuarios` (Bean Validation + Keycloak + proteção contra abuso).
- [ ] Restringir `log.sql` apenas ao perfil `%dev`.
