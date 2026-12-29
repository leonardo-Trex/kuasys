package br.unitins.resource;

import br.unitins.model.enums.Perfil;
import br.unitins.security.Roles;
import br.unitins.service.interfaces.ColecaoService;
import br.unitins.service.interfaces.EdicaoService;
import br.unitins.service.interfaces.EditoraService;
import br.unitins.service.interfaces.EnderecoService;
import br.unitins.service.interfaces.PedidoService;
import br.unitins.service.interfaces.QuadrinhoService;
import br.unitins.service.interfaces.QuadrinistaService;
import br.unitins.service.interfaces.UsuarioService;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@QuarkusTest
class EndpointSecurityTest {

    @InjectMock
    QuadrinhoService quadrinhoService;

    @InjectMock
    EdicaoService edicaoService;

    @InjectMock
    EditoraService editoraService;

    @InjectMock
    ColecaoService colecaoService;

    @InjectMock
    QuadrinistaService quadrinistaService;

    @InjectMock
    UsuarioService usuarioService;

    @InjectMock
    EnderecoService enderecoService;

    @InjectMock
    PedidoService pedidoService;

    @BeforeEach
    void setupMocks() {
        when(quadrinhoService.findAll()).thenReturn(List.of());
        when(edicaoService.findAll()).thenReturn(List.of());
        when(edicaoService.findByNome(anyString())).thenReturn(List.of());
        when(editoraService.findAll()).thenReturn(List.of());
        when(colecaoService.findAll()).thenReturn(List.of());
        when(quadrinistaService.findAll()).thenReturn(List.of());
        when(usuarioService.findAll()).thenReturn(List.of());
        when(usuarioService.findByNome(anyString())).thenReturn(List.of());
        when(enderecoService.findAll()).thenReturn(List.of());
        when(enderecoService.findByUsuarioId(anyLong())).thenReturn(List.of());
        when(enderecoService.findByUsuarioAutenticado()).thenReturn(List.of());
        when(pedidoService.findAll()).thenReturn(List.of());
        when(pedidoService.findByUsuario()).thenReturn(List.of());
        when(quadrinhoService.create(any())).thenReturn(null);
        when(edicaoService.create(any())).thenReturn(null);
        when(editoraService.create(any())).thenReturn(null);
        when(colecaoService.create(any())).thenReturn(null);
        when(quadrinistaService.create(any())).thenReturn(null);
        when(usuarioService.create(any())).thenReturn(null);
        when(enderecoService.create(any())).thenReturn(null);
        when(pedidoService.createPedido(any())).thenReturn(null);
    }

    @Test
    void perfilDeveMapearParaRolesDoKeycloak() {
        assertEquals(Roles.ADMIN, Perfil.ADMIN.getKeycloakRole());
        assertEquals(Roles.USER, Perfil.USUARIO.getKeycloakRole());
    }

    // =========================================================================
    // Cenário 1: Visitante anônimo (sem autenticação)
    // =========================================================================

    @Test
    void anonimoDeveAcessarEndpointsPublicos() {
        given().when().get("/quadrinhos").then().statusCode(200);
        given().when().get("/quadrinhos/1").then().statusCode(200);
        given().when().get("/edicoes").then().statusCode(200);
        given().when().get("/edicoes/1").then().statusCode(200);
        given().queryParam("nome", "Batman").when().get("/edicoes/buscar").then().statusCode(200);
        given().when().get("/editoras").then().statusCode(200);
        given().when().get("/editoras/1").then().statusCode(200);
        given().when().get("/colecoes").then().statusCode(200);
        given().when().get("/colecoes/1").then().statusCode(200);
        given().when().get("/quadrinistas").then().statusCode(200);
        given().when().get("/quadrinistas/1").then().statusCode(200);

        // Chaves PEM removidas de META-INF/resources não devem ser servidas via HTTP
        given().when().get("/private.pem").then().statusCode(404);
        given().when().get("/public.pem").then().statusCode(404);

        // Autocadastro de usuário é público
        given().contentType(ContentType.JSON).body("{}")
                .when().post("/usuarios")
                .then().statusCode(201);
    }

    @Test
    void anonimoDeveReceber401EmEndpointsProtegidos() {
        // Escrita de catálogo (admin)
        given().contentType(ContentType.JSON).body("{}").when().post("/quadrinhos").then().statusCode(401);
        given().contentType(ContentType.JSON).body("{}").when().put("/quadrinhos/1").then().statusCode(401);
        given().when().delete("/quadrinhos/1").then().statusCode(401);

        given().contentType(ContentType.JSON).body("{}").when().post("/edicoes").then().statusCode(401);
        given().contentType(ContentType.JSON).body("{}").when().put("/edicoes/1").then().statusCode(401);
        given().when().delete("/edicoes/1").then().statusCode(401);

        given().contentType(ContentType.JSON).body("{}").when().post("/editoras").then().statusCode(401);
        given().contentType(ContentType.JSON).body("{}").when().put("/editoras/1").then().statusCode(401);
        given().when().delete("/editoras/1").then().statusCode(401);

        given().contentType(ContentType.JSON).body("{}").when().post("/colecoes").then().statusCode(401);
        given().contentType(ContentType.JSON).body("{}").when().put("/colecoes/1").then().statusCode(401);
        given().when().delete("/colecoes/1").then().statusCode(401);

        given().contentType(ContentType.JSON).body("{}").when().post("/quadrinistas").then().statusCode(401);
        given().contentType(ContentType.JSON).body("{}").when().put("/quadrinistas/1").then().statusCode(401);
        given().when().delete("/quadrinistas/1").then().statusCode(401);

        // Gestão de usuários (admin e /me)
        given().when().get("/usuarios").then().statusCode(401);
        given().when().get("/usuarios/me").then().statusCode(401);
        given().when().get("/usuarios/1").then().statusCode(401);
        given().when().get("/usuarios/nome/joao").then().statusCode(401);
        given().when().get("/usuarios/login/joao").then().statusCode(401);
        given().when().get("/usuarios/email/joao@email.com").then().statusCode(401);
        given().when().delete("/usuarios/1").then().statusCode(401);

        // Endereços (admin / user+admin)
        given().when().get("/enderecos").then().statusCode(401);
        given().when().get("/enderecos/me").then().statusCode(401);
        given().when().get("/enderecos/1").then().statusCode(401);
        given().when().get("/enderecos/usuario/1").then().statusCode(401);
        given().contentType(ContentType.JSON).body("{}").when().post("/enderecos").then().statusCode(401);
        given().contentType(ContentType.JSON).body("{}").when().put("/enderecos/1").then().statusCode(401);

        // Pedidos (admin / user+admin)
        given().when().get("/pedidos").then().statusCode(401);
        given().when().get("/pedidos/me").then().statusCode(401);
        given().when().get("/pedidos/1").then().statusCode(401);
        given().contentType(ContentType.JSON).body("{}").when().post("/pedidos").then().statusCode(401);
    }

    // =========================================================================
    // Cenário 2: Usuário autenticado com role "user"
    // =========================================================================

    @Test
    @TestSecurity(user = "cliente", roles = Roles.USER)
    void usuarioComumDeveAcessarCatalogoEnderecosPropriosEPedidos() {
        given().when().get("/quadrinhos").then().statusCode(200);
        given().when().get("/edicoes").then().statusCode(200);
        given().when().get("/editoras").then().statusCode(200);
        given().when().get("/colecoes").then().statusCode(200);
        given().when().get("/quadrinistas").then().statusCode(200);

        given().when().get("/usuarios/me").then().statusCode(200);
        given().when().get("/enderecos/me").then().statusCode(200);
        given().when().get("/enderecos/1").then().statusCode(200);
        given().when().get("/enderecos/usuario/1").then().statusCode(200);
        given().contentType(ContentType.JSON).body("{}").when().post("/enderecos").then().statusCode(201);
        given().contentType(ContentType.JSON).body("{}").when().put("/enderecos/1").then().statusCode(200);

        given().when().get("/pedidos/me").then().statusCode(200);
        given().when().get("/pedidos/1").then().statusCode(200);
        given().contentType(ContentType.JSON).body("{}").when().post("/pedidos").then().statusCode(201);
    }

    @Test
    @TestSecurity(user = "cliente", roles = Roles.USER)
    void usuarioComumDeveReceber403EmEndpointsDeAdmin() {
        // Escrita de catálogo
        given().contentType(ContentType.JSON).body("{}").when().post("/quadrinhos").then().statusCode(403);
        given().contentType(ContentType.JSON).body("{}").when().put("/quadrinhos/1").then().statusCode(403);
        given().when().delete("/quadrinhos/1").then().statusCode(403);

        given().contentType(ContentType.JSON).body("{}").when().post("/edicoes").then().statusCode(403);
        given().contentType(ContentType.JSON).body("{}").when().put("/edicoes/1").then().statusCode(403);
        given().when().delete("/edicoes/1").then().statusCode(403);

        given().contentType(ContentType.JSON).body("{}").when().post("/editoras").then().statusCode(403);
        given().contentType(ContentType.JSON).body("{}").when().put("/editoras/1").then().statusCode(403);
        given().when().delete("/editoras/1").then().statusCode(403);

        given().contentType(ContentType.JSON).body("{}").when().post("/colecoes").then().statusCode(403);
        given().contentType(ContentType.JSON).body("{}").when().put("/colecoes/1").then().statusCode(403);
        given().when().delete("/colecoes/1").then().statusCode(403);

        given().contentType(ContentType.JSON).body("{}").when().post("/quadrinistas").then().statusCode(403);
        given().contentType(ContentType.JSON).body("{}").when().put("/quadrinistas/1").then().statusCode(403);
        given().when().delete("/quadrinistas/1").then().statusCode(403);

        // Gestão de usuários
        given().when().get("/usuarios").then().statusCode(403);
        given().when().get("/usuarios/1").then().statusCode(403);
        given().when().get("/usuarios/nome/joao").then().statusCode(403);
        given().when().get("/usuarios/login/joao").then().statusCode(403);
        given().when().get("/usuarios/email/joao@email.com").then().statusCode(403);
        given().when().delete("/usuarios/1").then().statusCode(403);

        // Listagem global de endereços e pedidos
        given().when().get("/enderecos").then().statusCode(403);
        given().when().get("/pedidos").then().statusCode(403);
    }

    // =========================================================================
    // Cenário 3: Administrador autenticado com role "admin"
    // =========================================================================

    @Test
    @TestSecurity(user = "administrador", roles = Roles.ADMIN)
    void adminDeveAcessarTodosOsEndpointsAdministrativosEOperacionais() {
        // Escrita de catálogo
        given().contentType(ContentType.JSON).body("{}").when().post("/quadrinhos").then().statusCode(201);
        given().contentType(ContentType.JSON).body("{}").when().put("/quadrinhos/1").then().statusCode(200);
        given().when().delete("/quadrinhos/1").then().statusCode(204);

        given().contentType(ContentType.JSON).body("{}").when().post("/edicoes").then().statusCode(201);
        given().contentType(ContentType.JSON).body("{}").when().put("/edicoes/1").then().statusCode(200);
        given().when().delete("/edicoes/1").then().statusCode(204);

        given().contentType(ContentType.JSON).body("{}").when().post("/editoras").then().statusCode(201);
        given().contentType(ContentType.JSON).body("{}").when().put("/editoras/1").then().statusCode(200);
        given().when().delete("/editoras/1").then().statusCode(204);

        given().contentType(ContentType.JSON).body("{}").when().post("/colecoes").then().statusCode(201);
        given().contentType(ContentType.JSON).body("{}").when().put("/colecoes/1").then().statusCode(200);
        given().when().delete("/colecoes/1").then().statusCode(204);

        given().contentType(ContentType.JSON).body("{}").when().post("/quadrinistas").then().statusCode(201);
        given().contentType(ContentType.JSON).body("{}").when().put("/quadrinistas/1").then().statusCode(200);
        given().when().delete("/quadrinistas/1").then().statusCode(204);

        // Gestão de usuários
        given().when().get("/usuarios").then().statusCode(200);
        given().when().get("/usuarios/me").then().statusCode(200);
        given().when().get("/usuarios/1").then().statusCode(200);
        given().when().get("/usuarios/nome/joao").then().statusCode(200);
        given().when().get("/usuarios/login/joao").then().statusCode(200);
        given().when().get("/usuarios/email/joao@email.com").then().statusCode(200);
        given().when().delete("/usuarios/1").then().statusCode(204);

        // Endereços e pedidos
        given().when().get("/enderecos").then().statusCode(200);
        given().when().get("/enderecos/me").then().statusCode(200);
        given().when().get("/enderecos/1").then().statusCode(200);
        given().when().get("/enderecos/usuario/1").then().statusCode(200);
        given().contentType(ContentType.JSON).body("{}").when().post("/enderecos").then().statusCode(201);
        given().contentType(ContentType.JSON).body("{}").when().put("/enderecos/1").then().statusCode(200);
        given().when().get("/pedidos").then().statusCode(200);
        given().when().get("/pedidos/me").then().statusCode(200);
        given().when().get("/pedidos/1").then().statusCode(200);
        given().contentType(ContentType.JSON).body("{}").when().post("/pedidos").then().statusCode(201);
    }

    // =========================================================================
    // Cenário 4: Usuário autenticado com role desconhecida
    // =========================================================================

    @Test
    @TestSecurity(user = "visitante", roles = "guest")
    void usuarioComRoleDesconhecidaDeveReceber403EmEndpointsProtegidos() {
        given().when().get("/quadrinhos").then().statusCode(200);
        given().when().get("/usuarios").then().statusCode(403);
        given().when().get("/usuarios/me").then().statusCode(403);
        given().when().get("/enderecos").then().statusCode(403);
        given().when().get("/enderecos/me").then().statusCode(403);
        given().when().get("/enderecos/1").then().statusCode(403);
        given().when().get("/pedidos").then().statusCode(403);
        given().when().get("/pedidos/me").then().statusCode(403);
        given().when().get("/pedidos/1").then().statusCode(403);
        given().contentType(ContentType.JSON).body("{}").when().post("/pedidos").then().statusCode(403);
        given().contentType(ContentType.JSON).body("{}").when().post("/colecoes").then().statusCode(403);
    }
}
