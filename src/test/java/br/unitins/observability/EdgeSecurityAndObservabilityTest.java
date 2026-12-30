package br.unitins.observability;

import br.unitins.dto.common.PageResponseDTO;
import br.unitins.security.RateLimiterService;
import br.unitins.service.interfaces.QuadrinhoService;
import br.unitins.service.interfaces.UsuarioService;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.inject.Inject;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;

@QuarkusTest
class EdgeSecurityAndObservabilityTest {

    private static final String USUARIO_VALIDO_JSON = """
            {"nome":"João Silva","email":"joao@email.com","cpf":"529.982.247-25","telefone":"(63) 99999-0000","senha":"SenhaForte123"}
            """;

    @InjectMock
    QuadrinhoService quadrinhoService;

    @InjectMock
    UsuarioService usuarioService;

    @Inject
    RateLimiterService rateLimiterService;

    @BeforeEach
    void setup() {
        rateLimiterService.reset();
        when(quadrinhoService.findAll(any(), any(), anyInt(), anyInt(), any(), any()))
                .thenReturn(PageResponseDTO.empty(0, 20));
        when(usuarioService.create(any())).thenReturn(null);
    }

    @AfterEach
    void tearDown() {
        rateLimiterService.reset();
    }

    @Test
    void respostasDevemIncluirHeadersDeSegurancaECorrelationId() {
        // Sem X-Correlation-Id -> deve gerar automaticamente
        given().when().get("/quadrinhos")
                .then()
                .statusCode(200)
                .header("X-Content-Type-Options", equalTo("nosniff"))
                .header("X-Frame-Options", equalTo("DENY"))
                .header("Referrer-Policy", equalTo("no-referrer"))
                .header("Permissions-Policy", containsString("geolocation=()"))
                .header("X-Correlation-Id", notNullValue());

        // Com X-Correlation-Id válido -> deve ecoar exatamente o mesmo
        given().header("X-Correlation-Id", "req-kuasys-12345")
                .when().get("/quadrinhos")
                .then()
                .statusCode(200)
                .header("X-Correlation-Id", equalTo("req-kuasys-12345"));
    }

    @Test
    void postUsuariosDeveAplicarRateLimitingERetornar429EmProblemDetail() {
        for (int i = 0; i < 10; i++) {
            given().header("X-Forwarded-For", "203.0.113.42")
                    .contentType(ContentType.JSON)
                    .body(USUARIO_VALIDO_JSON)
                    .when().post("/usuarios")
                    .then()
                    .statusCode(201)
                    .header("X-RateLimit-Limit", equalTo("10"));
        }

        // 11ª requisição na mesma janela -> 429 Too Many Requests
        given().header("X-Forwarded-For", "203.0.113.42")
                .contentType(ContentType.JSON)
                .body(USUARIO_VALIDO_JSON)
                .when().post("/usuarios")
                .then()
                .statusCode(429)
                .header("Retry-After", notNullValue())
                .header("X-RateLimit-Remaining", equalTo("0"))
                .body("status", equalTo(429))
                .body("title", equalTo("Too Many Requests"));
    }

    @Test
    void endpointsDeHealthLivenessEMetricasDevemResponder200() {
        given().when().get("/q/health/live")
                .then()
                .statusCode(200)
                .body("status", equalTo("UP"));

        given().when().get("/q/metrics")
                .then()
                .statusCode(200)
                .body(containsString("jvm_"));
    }
}
