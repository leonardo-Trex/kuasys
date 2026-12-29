package br.unitins.resource;

import br.unitins.dto.common.PageResponseDTO;
import br.unitins.model.enums.Perfil;
import br.unitins.security.Roles;
import br.unitins.service.interfaces.CarrinhoService;
import br.unitins.service.interfaces.ColecaoService;
import br.unitins.service.interfaces.CreditoService;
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
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

@QuarkusTest
class EndpointSecurityTest {

    private static final String QUADRINHO_JSON = """
            {"titulo":"Watchmen","sinopse":"Clássico","genero":"ACAO"}
            """;

    private static final String EDICAO_JSON = """
            {"nome":"Watchmen #1","descricao":"Edição definitiva","preco":89.90,"numero":1,"dataPublicacao":"2020-01-01","isbn":"978-0-306-40615-7","tiragem":500,"tipoCapaId":2,"dimensoes":"17x26","colecaoId":1,"editoraId":1,"quadrinhoId":1,"estoque":10}
            """;

    private static final String EDITORA_JSON = """
            {"nome":"Panini","cnpj":"11.222.333/0001-81"}
            """;

    private static final String COLECAO_JSON = """
            {"nome":"DC Black Label","descricao":"Selo adulto","editoraId":1,"dataInicioPublicacao":"2020-01-01","dataFimPublicacao":null}
            """;

    private static final String QUADRINISTA_JSON = """
            {"nome":"Alan Moore","nacionalidade":"Britânico","dataNascimento":"1953-11-18"}
            """;

    private static final String CREDITO_JSON = """
            {"funcao":"ROTEIRISTA","quadrinhoId":1,"quadrinistaId":1}
            """;

    private static final String USUARIO_JSON = """
            {"nome":"João Silva","email":"joao@email.com","cpf":"529.982.247-25","telefone":"(63) 99999-0000","senha":"SenhaForte123"}
            """;

    private static final String ENDERECO_JSON = """
            {"logradouro":"Quadra 104 Sul","numero":"10","complemento":"Casa 1","bairro":"Plano Diretor Sul","cidade":"Palmas","estado":"TO","cep":"77000-000"}
            """;

    private static final String PEDIDO_JSON = """
            {"enderecoId":1,"itens":[{"edicaoId":1,"quantidade":2}]}
            """;

    private static final String PEDIDO_STATUS_JSON = """
            {"status":"AGUARDANDO_PAGAMENTO"}
            """;

    private static final String CARRINHO_ITEM_JSON = """
            {"edicaoId":1,"quantidade":2}
            """;

    private static final String CARRINHO_UPDATE_JSON = """
            {"quantidade":3}
            """;

    private static final String CARRINHO_CHECKOUT_JSON = """
            {"enderecoId":1}
            """;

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
    CreditoService creditoService;

    @InjectMock
    UsuarioService usuarioService;

    @InjectMock
    EnderecoService enderecoService;

    @InjectMock
    PedidoService pedidoService;

    @InjectMock
    CarrinhoService carrinhoService;

    @BeforeEach
    void setupMocks() {
        when(quadrinhoService.findAll(any(), any(), anyInt(), anyInt(), any(), any())).thenReturn(PageResponseDTO.empty(0, 20));
        when(edicaoService.findAll(any(), any(), any(), any(), any(), any(), any(), any(), anyInt(), anyInt(), any(), any())).thenReturn(PageResponseDTO.empty(0, 20));
        when(editoraService.findAll(any(), anyInt(), anyInt(), any(), any())).thenReturn(PageResponseDTO.empty(0, 20));
        when(colecaoService.findAll(any(), any(), any(), anyInt(), anyInt(), any(), any())).thenReturn(PageResponseDTO.empty(0, 20));
        when(quadrinistaService.findAll(any(), any(), anyInt(), anyInt(), any(), any())).thenReturn(PageResponseDTO.empty(0, 20));
        when(creditoService.findAll(any(), any(), any(), anyInt(), anyInt(), any(), any())).thenReturn(PageResponseDTO.empty(0, 20));
        when(creditoService.create(any())).thenReturn(null);
        when(usuarioService.findAll(any(), any(), anyInt(), anyInt(), any(), any())).thenReturn(PageResponseDTO.empty(0, 20));
        when(enderecoService.findAll(any(), any(), any(), anyInt(), anyInt(), any(), any())).thenReturn(PageResponseDTO.empty(0, 20));
        when(enderecoService.findByUsuarioId(anyLong(), anyInt(), anyInt(), any(), any())).thenReturn(PageResponseDTO.empty(0, 20));
        when(enderecoService.findByUsuarioAutenticado(anyInt(), anyInt(), any(), any())).thenReturn(PageResponseDTO.empty(0, 20));
        when(pedidoService.findAll(any(), any(), anyInt(), anyInt(), any(), any())).thenReturn(PageResponseDTO.empty(0, 20));
        when(pedidoService.findByUsuario(any(), anyInt(), anyInt(), any(), any())).thenReturn(PageResponseDTO.empty(0, 20));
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
        given().when().get("/creditos").then().statusCode(200);
        given().when().get("/creditos/1").then().statusCode(200);
        given().when().get("/creditos/quadrinho/1").then().statusCode(200);
        given().when().get("/creditos/quadrinista/1").then().statusCode(200);
        given().when().get("/creditos/funcao/ROTEIRISTA").then().statusCode(200);

        // Chaves PEM removidas de META-INF/resources não devem ser servidas via HTTP
        given().when().get("/private.pem").then().statusCode(404);
        given().when().get("/public.pem").then().statusCode(404);

        // Autocadastro de usuário é público
        given().contentType(ContentType.JSON).body(USUARIO_JSON)
                .when().post("/usuarios")
                .then().statusCode(201);
    }

    @Test
    void anonimoDeveReceber401EmEndpointsProtegidos() {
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

        given().contentType(ContentType.JSON).body("{}").when().post("/creditos").then().statusCode(401);
        given().contentType(ContentType.JSON).body("{}").when().put("/creditos/1").then().statusCode(401);
        given().when().delete("/creditos/1").then().statusCode(401);

        given().when().get("/usuarios").then().statusCode(401);
        given().when().get("/usuarios/me").then().statusCode(401);
        given().when().get("/usuarios/1").then().statusCode(401);
        given().when().get("/usuarios/nome/joao").then().statusCode(401);
        given().when().get("/usuarios/email/joao@email.com").then().statusCode(401);
        given().when().delete("/usuarios/1").then().statusCode(401);

        given().when().get("/enderecos").then().statusCode(401);
        given().when().get("/enderecos/me").then().statusCode(401);
        given().when().get("/enderecos/1").then().statusCode(401);
        given().when().get("/enderecos/usuario/1").then().statusCode(401);
        given().contentType(ContentType.JSON).body("{}").when().post("/enderecos").then().statusCode(401);
        given().contentType(ContentType.JSON).body("{}").when().put("/enderecos/1").then().statusCode(401);
        given().when().patch("/enderecos/1/principal").then().statusCode(401);
        given().when().delete("/enderecos/1").then().statusCode(401);

        given().when().get("/pedidos").then().statusCode(401);
        given().when().get("/pedidos/me").then().statusCode(401);
        given().when().get("/pedidos/1").then().statusCode(401);
        given().contentType(ContentType.JSON).body("{}").when().post("/pedidos").then().statusCode(401);
        given().contentType(ContentType.JSON).body("{}").when().patch("/pedidos/1/status").then().statusCode(401);
        given().when().patch("/pedidos/1/cancelar").then().statusCode(401);

        given().when().get("/carrinho").then().statusCode(401);
        given().contentType(ContentType.JSON).body("{}").when().post("/carrinho/itens").then().statusCode(401);
        given().contentType(ContentType.JSON).body("{}").when().put("/carrinho/itens/1").then().statusCode(401);
        given().when().delete("/carrinho/itens/1").then().statusCode(401);
        given().when().delete("/carrinho").then().statusCode(401);
        given().contentType(ContentType.JSON).body("{}").when().post("/carrinho/checkout").then().statusCode(401);
    }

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
        given().contentType(ContentType.JSON).body(ENDERECO_JSON).when().post("/enderecos").then().statusCode(201);
        given().contentType(ContentType.JSON).body(ENDERECO_JSON).when().put("/enderecos/1").then().statusCode(200);
        given().when().patch("/enderecos/1/principal").then().statusCode(204);
        given().when().delete("/enderecos/1").then().statusCode(204);

        given().when().get("/pedidos/me").then().statusCode(200);
        given().when().get("/pedidos/1").then().statusCode(200);
        given().contentType(ContentType.JSON).body(PEDIDO_JSON).when().post("/pedidos").then().statusCode(201);
        given().when().patch("/pedidos/1/cancelar").then().statusCode(200);

        given().when().get("/carrinho").then().statusCode(200);
        given().contentType(ContentType.JSON).body(CARRINHO_ITEM_JSON).when().post("/carrinho/itens").then().statusCode(200);
        given().contentType(ContentType.JSON).body(CARRINHO_UPDATE_JSON).when().put("/carrinho/itens/1").then().statusCode(200);
        given().when().delete("/carrinho/itens/1").then().statusCode(204);
        given().when().delete("/carrinho").then().statusCode(204);
        given().contentType(ContentType.JSON).body(CARRINHO_CHECKOUT_JSON).when().post("/carrinho/checkout").then().statusCode(201);
    }

    @Test
    @TestSecurity(user = "cliente", roles = Roles.USER)
    void usuarioComumDeveReceber403EmEndpointsDeAdmin() {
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

        given().contentType(ContentType.JSON).body("{}").when().post("/creditos").then().statusCode(403);
        given().contentType(ContentType.JSON).body("{}").when().put("/creditos/1").then().statusCode(403);
        given().when().delete("/creditos/1").then().statusCode(403);

        given().when().get("/usuarios").then().statusCode(403);
        given().when().get("/usuarios/1").then().statusCode(403);
        given().when().get("/usuarios/nome/joao").then().statusCode(403);
        given().when().get("/usuarios/email/joao@email.com").then().statusCode(403);
        given().when().delete("/usuarios/1").then().statusCode(403);

        given().when().get("/enderecos").then().statusCode(403);
        given().when().get("/pedidos").then().statusCode(403);
        given().contentType(ContentType.JSON).body("{}").when().patch("/pedidos/1/status").then().statusCode(403);
    }

    @Test
    @TestSecurity(user = "administrador", roles = Roles.ADMIN)
    void adminDeveAcessarTodosOsEndpointsAdministrativosEOperacionais() {
        given().contentType(ContentType.JSON).body(QUADRINHO_JSON).when().post("/quadrinhos").then().statusCode(201);
        given().contentType(ContentType.JSON).body(QUADRINHO_JSON).when().put("/quadrinhos/1").then().statusCode(200);
        given().when().delete("/quadrinhos/1").then().statusCode(204);

        given().contentType(ContentType.JSON).body(EDICAO_JSON).when().post("/edicoes").then().statusCode(201);
        given().contentType(ContentType.JSON).body(EDICAO_JSON).when().put("/edicoes/1").then().statusCode(200);
        given().when().delete("/edicoes/1").then().statusCode(204);

        given().contentType(ContentType.JSON).body(EDITORA_JSON).when().post("/editoras").then().statusCode(201);
        given().contentType(ContentType.JSON).body(EDITORA_JSON).when().put("/editoras/1").then().statusCode(200);
        given().when().delete("/editoras/1").then().statusCode(204);

        given().contentType(ContentType.JSON).body(COLECAO_JSON).when().post("/colecoes").then().statusCode(201);
        given().contentType(ContentType.JSON).body(COLECAO_JSON).when().put("/colecoes/1").then().statusCode(200);
        given().when().delete("/colecoes/1").then().statusCode(204);

        given().contentType(ContentType.JSON).body(QUADRINISTA_JSON).when().post("/quadrinistas").then().statusCode(201);
        given().contentType(ContentType.JSON).body(QUADRINISTA_JSON).when().put("/quadrinistas/1").then().statusCode(200);
        given().when().delete("/quadrinistas/1").then().statusCode(204);

        given().contentType(ContentType.JSON).body(CREDITO_JSON).when().post("/creditos").then().statusCode(201);
        given().contentType(ContentType.JSON).body(CREDITO_JSON).when().put("/creditos/1").then().statusCode(200);
        given().when().delete("/creditos/1").then().statusCode(204);

        given().when().get("/usuarios").then().statusCode(200);
        given().when().get("/usuarios/me").then().statusCode(200);
        given().when().get("/usuarios/1").then().statusCode(200);
        given().when().get("/usuarios/nome/joao").then().statusCode(200);
        given().when().get("/usuarios/email/joao@email.com").then().statusCode(200);
        given().when().delete("/usuarios/1").then().statusCode(204);

        given().when().get("/enderecos").then().statusCode(200);
        given().when().get("/enderecos/me").then().statusCode(200);
        given().when().get("/enderecos/1").then().statusCode(200);
        given().when().get("/enderecos/usuario/1").then().statusCode(200);
        given().contentType(ContentType.JSON).body(ENDERECO_JSON).when().post("/enderecos").then().statusCode(201);
        given().contentType(ContentType.JSON).body(ENDERECO_JSON).when().put("/enderecos/1").then().statusCode(200);
        given().when().patch("/enderecos/1/principal").then().statusCode(204);
        given().when().delete("/enderecos/1").then().statusCode(204);
        given().when().get("/pedidos").then().statusCode(200);
        given().when().get("/pedidos/me").then().statusCode(200);
        given().when().get("/pedidos/1").then().statusCode(200);
        given().contentType(ContentType.JSON).body(PEDIDO_JSON).when().post("/pedidos").then().statusCode(201);
        given().contentType(ContentType.JSON).body(PEDIDO_STATUS_JSON).when().patch("/pedidos/1/status").then().statusCode(200);
        given().when().patch("/pedidos/1/cancelar").then().statusCode(200);

        given().when().get("/carrinho").then().statusCode(200);
        given().contentType(ContentType.JSON).body(CARRINHO_ITEM_JSON).when().post("/carrinho/itens").then().statusCode(200);
        given().contentType(ContentType.JSON).body(CARRINHO_UPDATE_JSON).when().put("/carrinho/itens/1").then().statusCode(200);
        given().when().delete("/carrinho/itens/1").then().statusCode(204);
        given().when().delete("/carrinho").then().statusCode(204);
        given().contentType(ContentType.JSON).body(CARRINHO_CHECKOUT_JSON).when().post("/carrinho/checkout").then().statusCode(201);
    }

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
        given().contentType(ContentType.JSON).body("{}").when().patch("/pedidos/1/status").then().statusCode(403);
        given().when().patch("/pedidos/1/cancelar").then().statusCode(403);
        given().when().patch("/enderecos/1/principal").then().statusCode(403);
        given().when().delete("/enderecos/1").then().statusCode(403);
        given().when().get("/carrinho").then().statusCode(403);
        given().contentType(ContentType.JSON).body("{}").when().post("/carrinho/itens").then().statusCode(403);
        given().contentType(ContentType.JSON).body("{}").when().post("/carrinho/checkout").then().statusCode(403);
        given().contentType(ContentType.JSON).body("{}").when().post("/colecoes").then().statusCode(403);
    }
}
