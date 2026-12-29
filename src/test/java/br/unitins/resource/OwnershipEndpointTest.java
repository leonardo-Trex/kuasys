package br.unitins.resource;

import br.unitins.model.BaseEntity;
import br.unitins.model.Edicao;
import br.unitins.model.Editora;
import br.unitins.model.Endereco;
import br.unitins.model.EnderecoEntrega;
import br.unitins.model.Pedido;
import br.unitins.model.Quadrinho;
import br.unitins.model.Usuario;
import br.unitins.model.enums.GeneroQuadrinho;
import br.unitins.model.enums.TipoCapa;
import br.unitins.repository.EdicaoRepository;
import br.unitins.repository.EnderecoRepository;
import br.unitins.repository.PedidoRepository;
import br.unitins.repository.UsuarioRepository;
import br.unitins.repository.common.PageResult;
import br.unitins.security.Roles;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.when;

@QuarkusTest
class OwnershipEndpointTest {

    @InjectMock
    UsuarioRepository usuarioRepository;

    @InjectMock
    EnderecoRepository enderecoRepository;

    @InjectMock
    PedidoRepository pedidoRepository;

    @InjectMock
    EdicaoRepository edicaoRepository;

    private Usuario joao;
    private Usuario maria;
    private Endereco enderecoJoao;
    private Endereco enderecoMaria;
    private Pedido pedidoJoao;
    private Pedido pedidoMaria;

    @BeforeEach
    void setupFixtures() {
        joao = novoUsuario(1L, "kc-joao", "João Silva", "joao@email.com");
        maria = novoUsuario(2L, "kc-maria", "Maria Santos", "maria@email.com");

        enderecoJoao = novoEndereco(10L, "Rua do João", joao);
        enderecoMaria = novoEndereco(20L, "Rua da Maria", maria);

        Edicao edicao = novaEdicao(1L, "Watchmen #1", new BigDecimal("25.00"), 10);

        pedidoJoao = novoPedido(100L, joao, enderecoJoao, edicao, 2);
        pedidoMaria = novoPedido(200L, maria, enderecoMaria, edicao, 3);

        when(usuarioRepository.findByKeycloakId("kc-joao")).thenReturn(joao);
        when(usuarioRepository.findByKeycloakId("kc-maria")).thenReturn(maria);

        when(enderecoRepository.findByIdComUsuario(10L)).thenReturn(enderecoJoao);
        when(enderecoRepository.findByIdComUsuario(20L)).thenReturn(enderecoMaria);
        when(enderecoRepository.findByUsuarioId(1L)).thenReturn(List.of(enderecoJoao));
        when(enderecoRepository.findByUsuarioId(2L)).thenReturn(List.of(enderecoMaria));
        when(enderecoRepository.buscarPaginado(eq(1L), isNull(), isNull(), any()))
                .thenReturn(new PageResult<>(List.of(enderecoJoao), 1L));
        when(enderecoRepository.buscarPaginado(eq(2L), isNull(), isNull(), any()))
                .thenReturn(new PageResult<>(List.of(enderecoMaria), 1L));

        when(pedidoRepository.findByIdComItens(100L)).thenReturn(pedidoJoao);
        when(pedidoRepository.findByIdComItens(200L)).thenReturn(pedidoMaria);
        when(pedidoRepository.buscarPaginado(any(), eq(1L), any()))
                .thenReturn(new PageResult<>(List.of(pedidoJoao), 1L));
        when(pedidoRepository.buscarPaginado(any(), eq(2L), any()))
                .thenReturn(new PageResult<>(List.of(pedidoMaria), 1L));

        when(edicaoRepository.findById(1L)).thenReturn(edicao);
    }

    @Test
    @TestSecurity(user = "kc-joao", roles = Roles.USER)
    void usuarioDeveAcessarPropriosDadosEnderecosEPedidos() {
        given().when().get("/usuarios/me")
                .then().statusCode(200)
                .body("email", equalTo("joao@email.com"));

        given().when().get("/enderecos/me")
                .then().statusCode(200)
                .body("items", hasSize(1))
                .body("items[0].logradouro", equalTo("Rua do João"))
                .body("items[0].principal", equalTo(true))
                .body("page", equalTo(0))
                .body("size", equalTo(20))
                .body("totalElements", equalTo(1))
                .body("totalPages", equalTo(1));

        given().when().get("/enderecos/10")
                .then().statusCode(200)
                .body("logradouro", equalTo("Rua do João"));

        given().when().get("/enderecos/usuario/1")
                .then().statusCode(200)
                .body("items", hasSize(1))
                .body("totalElements", equalTo(1));

        given().contentType(ContentType.JSON)
                .body("""
                        {
                          "logradouro": "Rua Atualizada",
                          "numero": "42",
                          "complemento": "Casa",
                          "bairro": "Centro",
                          "cidade": "Palmas",
                          "estado": "TO",
                          "cep": "77000-000"
                        }
                        """)
                .when().put("/enderecos/10")
                .then().statusCode(200);

        given().when().get("/pedidos/me")
                .then().statusCode(200)
                .body("items", hasSize(1))
                .body("totalElements", equalTo(1));

        given().when().get("/pedidos/100")
                .then().statusCode(200)
                .body("usuarioId", equalTo(1))
                .body("statusPedido", equalTo("PENDENTE"));

        given().contentType(ContentType.JSON)
                .body("""
                        {
                          "enderecoId": 10,
                          "itens": [
                            { "edicaoId": 1, "quantidade": 2 }
                          ]
                        }
                        """)
                .when().post("/pedidos")
                .then().statusCode(201)
                .body("usuarioId", equalTo(1))
                .body("statusPedido", equalTo("PENDENTE"))
                .body("valorTotal", equalTo(50.00f))
                .body("enderecoEntrega.logradouro", equalTo("Rua Atualizada"))
                .body("itens", hasSize(1))
                .body("itens[0].produtoNome", equalTo("Watchmen #1"))
                .body("itens[0].subTotal", equalTo(50.00f));

        given().when().patch("/pedidos/100/cancelar")
                .then().statusCode(200)
                .body("statusPedido", equalTo("CANCELADO"));

        given().when().patch("/enderecos/10/principal")
                .then().statusCode(204);
    }

    @Test
    @TestSecurity(user = "kc-joao", roles = Roles.USER)
    void usuarioDeveReceber403AoTentarAcessarOuAlterarRecursosDeOutroUsuario() {
        given().when().get("/enderecos/20")
                .then().statusCode(403);

        given().when().get("/enderecos/usuario/2")
                .then().statusCode(403);

        given().contentType(ContentType.JSON)
                .body("""
                        {
                          "logradouro": "Rua Invadida",
                          "numero": "99",
                          "complemento": "",
                          "bairro": "Centro",
                          "cidade": "Palmas",
                          "estado": "TO",
                          "cep": "77000-000"
                        }
                        """)
                .when().put("/enderecos/20")
                .then().statusCode(403);

        given().when().get("/pedidos/200")
                .then().statusCode(403);

        given().when().patch("/pedidos/200/cancelar")
                .then().statusCode(403);

        given().contentType(ContentType.JSON)
                .body("""
                        {
                          "enderecoId": 20,
                          "itens": [
                            { "edicaoId": 1, "quantidade": 1 }
                          ]
                        }
                        """)
                .when().post("/pedidos")
                .then().statusCode(403);

        given().when().patch("/enderecos/20/principal")
                .then().statusCode(403);

        given().when().delete("/enderecos/20")
                .then().statusCode(403);
    }

    @Test
    @TestSecurity(user = "kc-admin", roles = Roles.ADMIN)
    void adminDeveConseguirAcessarEAlterarRecursosDeQualquerUsuario() {
        given().when().get("/enderecos/20")
                .then().statusCode(200)
                .body("logradouro", equalTo("Rua da Maria"));

        given().when().get("/enderecos/usuario/2")
                .then().statusCode(200)
                .body("items", hasSize(1));

        given().contentType(ContentType.JSON)
                .body("""
                        {
                          "logradouro": "Rua Atualizada Admin",
                          "numero": "10",
                          "complemento": "",
                          "bairro": "Centro",
                          "cidade": "Palmas",
                          "estado": "TO",
                          "cep": "77000-000"
                        }
                        """)
                .when().put("/enderecos/20")
                .then().statusCode(200);

        given().when().get("/pedidos/200")
                .then().statusCode(200)
                .body("usuarioId", equalTo(2));

        given().contentType(ContentType.JSON)
                .body("""
                        {"status":"AGUARDANDO_PAGAMENTO"}
                        """)
                .when().patch("/pedidos/200/status")
                .then().statusCode(200)
                .body("statusPedido", equalTo("AGUARDANDO_PAGAMENTO"));

        given().when().patch("/pedidos/200/cancelar")
                .then().statusCode(200)
                .body("statusPedido", equalTo("CANCELADO"));
    }

    @Test
    @TestSecurity(user = "kc-joao", roles = Roles.USER)
    void recursosInexistentesDevemRetornar404() {
        given().when().get("/enderecos/999").then().statusCode(404);
        given().when().get("/pedidos/999").then().statusCode(404);
    }

    private static Usuario novoUsuario(Long id, String keycloakId, String nome, String email) {
        Usuario u = new Usuario(keycloakId, nome, email, "111.222.333-0" + id, "(63) 99999-000" + id);
        setId(u, id);
        return u;
    }

    private static Endereco novoEndereco(Long id, String logradouro, Usuario usuario) {
        Endereco e = new Endereco(logradouro, "10", null, "Centro", "Palmas", "TO", "77000-000", true);
        usuario.addEndereco(e);
        setId(e, id);
        return e;
    }

    private static Edicao novaEdicao(Long id, String nome, BigDecimal preco, int estoque) {
        Editora editora = new Editora("Panini", "11.222.333/0001-81");
        setId(editora, 1L);
        Quadrinho quadrinho = new Quadrinho("Watchmen", "Clássico", GeneroQuadrinho.ACAO);
        setId(quadrinho, 1L);
        Edicao edicao = new Edicao(
                nome, "Edição especial", preco, estoque, 1,
                LocalDate.of(2020, 1, 1), "978-0-306-40615-7", 500,
                TipoCapa.CAPA_DURA, "17x26", editora, quadrinho, null
        );
        setId(edicao, id);
        return edicao;
    }

    private static Pedido novoPedido(Long id, Usuario usuario, Endereco endereco, Edicao edicao, int quantidade) {
        Pedido p = new Pedido(usuario, EnderecoEntrega.from(endereco));
        p.adicionarItem(edicao, quantidade);
        setId(p, id);
        return p;
    }

    private static void setId(BaseEntity entity, Long id) {
        try {
            Field idField = BaseEntity.class.getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(entity, id);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
