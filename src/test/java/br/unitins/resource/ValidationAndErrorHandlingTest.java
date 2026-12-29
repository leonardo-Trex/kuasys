package br.unitins.resource;

import br.unitins.exceptions.ConflictException;
import br.unitins.exceptions.ValidationException;
import br.unitins.security.Roles;
import br.unitins.service.interfaces.EdicaoService;
import br.unitins.service.interfaces.EditoraService;
import br.unitins.service.interfaces.EnderecoService;
import br.unitins.service.interfaces.PedidoService;
import br.unitins.service.interfaces.QuadrinhoService;
import br.unitins.service.interfaces.UsuarioService;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import io.restassured.http.ContentType;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.NotFoundException;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@QuarkusTest
class ValidationAndErrorHandlingTest {

    @InjectMock
    UsuarioService usuarioService;

    @InjectMock
    EditoraService editoraService;

    @InjectMock
    EdicaoService edicaoService;

    @InjectMock
    EnderecoService enderecoService;

    @InjectMock
    PedidoService pedidoService;

    @InjectMock
    QuadrinhoService quadrinhoService;

    @Test
    void postUsuarioComDadosInvalidosDeveRetornar400EmProblemDetail() {
        given().contentType(ContentType.JSON)
                .body("""
                        {"nome":"","email":"invalido","cpf":"111.111.111-11","telefone":"123","senha":"123"}
                        """)
                .when().post("/usuarios")
                .then()
                .statusCode(400)
                .body("status", equalTo(400))
                .body("title", equalTo("Validation Error"))
                .body("errors.nome", notNullValue())
                .body("errors.email", notNullValue())
                .body("errors.cpf", notNullValue())
                .body("errors.senha", notNullValue());
    }

    @Test
    @TestSecurity(user = "admin", roles = Roles.ADMIN)
    void postEditoraEEdicaoComCnpjEIsbnInvalidosDevemRetornar400() {
        given().contentType(ContentType.JSON)
                .body("""
                        {"nome":"Editora X","cnpj":"12345"}
                        """)
                .when().post("/editoras")
                .then()
                .statusCode(400)
                .body("errors.cnpj", notNullValue());

        given().contentType(ContentType.JSON)
                .body("""
                        {"nome":"HQ #1","descricao":"Desc","preco":-10,"numero":1,"isbn":"32412","tipoCapaId":1,"editoraId":1,"quadrinhoId":1,"estoque":-1}
                        """)
                .when().post("/edicoes")
                .then()
                .statusCode(400)
                .body("errors.preco", notNullValue())
                .body("errors.isbn", notNullValue())
                .body("errors.estoque", notNullValue());

        given().contentType(ContentType.JSON)
                .body("{}")
                .when().post("/creditos")
                .then()
                .statusCode(400)
                .body("errors.funcao", notNullValue())
                .body("errors.quadrinhoId", notNullValue())
                .body("errors.quadrinistaId", notNullValue());
    }

    @Test
    @TestSecurity(user = "cliente", roles = Roles.USER)
    void postEnderecoEPedidoComCepEQuantidadeInvalidosDevemRetornar400() {
        given().contentType(ContentType.JSON)
                .body("""
                        {"logradouro":"Rua A","numero":"1","bairro":"Centro","cidade":"Palmas","estado":"tocantins","cep":"999"}
                        """)
                .when().post("/enderecos")
                .then()
                .statusCode(400)
                .body("errors.estado", notNullValue())
                .body("errors.cep", notNullValue());

        given().contentType(ContentType.JSON)
                .body("""
                        {"itens":[{"edicaoId":1,"quantidade":0}]}
                        """)
                .when().post("/pedidos")
                .then()
                .statusCode(400)
                .body("status", equalTo(400))
                .body("errors.enderecoId", notNullValue());

        given().contentType(ContentType.JSON)
                .body("""
                        {"edicaoId":0,"quantidade":0}
                        """)
                .when().post("/carrinho/itens")
                .then()
                .statusCode(400)
                .body("errors.edicaoId", notNullValue())
                .body("errors.quantidade", notNullValue());

        given().contentType(ContentType.JSON)
                .body("{}")
                .when().post("/carrinho/checkout")
                .then()
                .statusCode(400)
                .body("errors.enderecoId", notNullValue());
    }

    @Test
    @TestSecurity(user = "cliente", roles = Roles.USER)
    void excecoesNotFoundForbiddenEConflictDevemRetornarProblemDetailPadronizado() {
        when(quadrinhoService.findById(999L)).thenThrow(new NotFoundException("Quadrinho não encontrado."));
        when(enderecoService.findById(20L)).thenThrow(new ForbiddenException("Acesso negado ao endereço."));
        when(usuarioService.create(any())).thenThrow(new ConflictException("CPF já cadastrado."));

        given().when().get("/quadrinhos/999")
                .then()
                .statusCode(404)
                .body("status", equalTo(404))
                .body("title", equalTo("Not Found"))
                .body("detail", equalTo("Quadrinho não encontrado."));

        given().when().get("/enderecos/20")
                .then()
                .statusCode(403)
                .body("status", equalTo(403))
                .body("title", equalTo("Forbidden"))
                .body("detail", equalTo("Acesso negado ao endereço."));

        given().contentType(ContentType.JSON)
                .body("""
                        {"nome":"João Silva","email":"joao@email.com","cpf":"529.982.247-25","telefone":"(63) 99999-0000","senha":"SenhaForte123"}
                        """)
                .when().post("/usuarios")
                .then()
                .statusCode(409)
                .body("status", equalTo(409))
                .body("title", equalTo("Conflict"))
                .body("detail", equalTo("CPF já cadastrado."));

        when(quadrinhoService.findAll(any(), any(), org.mockito.ArgumentMatchers.eq(-1), org.mockito.ArgumentMatchers.anyInt(), any(), any()))
                .thenThrow(new ValidationException("O número da página (page) deve ser maior ou igual a zero."));

        given().queryParam("page", -1)
                .when().get("/quadrinhos")
                .then()
                .statusCode(400)
                .body("status", equalTo(400));
    }
}
