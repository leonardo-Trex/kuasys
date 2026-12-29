package br.unitins.dto.common;

import br.unitins.exceptions.ValidationException;
import br.unitins.repository.ColecaoRepository;
import br.unitins.repository.EdicaoRepository;
import br.unitins.repository.EditoraRepository;
import br.unitins.repository.QuadrinhoRepository;
import br.unitins.service.EdicaoServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class PaginationAndFilteringTest {

    private static final Map<String, String> ALLOWED_SORTS = Map.of(
            "id", "e.id",
            "nome", "e.nome",
            "preco", "e.preco"
    );

    @InjectMocks
    EdicaoServiceImpl edicaoService;

    @Mock
    EdicaoRepository edicaoRepository;

    @Mock
    QuadrinhoRepository quadrinhoRepository;

    @Mock
    EditoraRepository editoraRepository;

    @Mock
    ColecaoRepository colecaoRepository;

    @Test
    void pageRequest_deveAplicarDefaultsEValidarWhitelistDeOrdenacao() {
        PageRequest padrao = PageRequest.of(0, 20, null, null, ALLOWED_SORTS, "nome");
        assertEquals(0, padrao.page());
        assertEquals(20, padrao.size());
        assertEquals(0, padrao.offset());
        assertEquals("e.nome", padrao.jpqlSortExpression());
        assertEquals("ASC", padrao.direction());
        assertEquals(" ORDER BY e.nome ASC", padrao.orderByClause());

        PageRequest custom = PageRequest.of(2, 15, "preco", "desc", ALLOWED_SORTS, "nome");
        assertEquals(30, custom.offset());
        assertEquals(" ORDER BY e.preco DESC", custom.orderByClause());
    }

    @Test
    void pageRequest_deveRejeitarParametrosInvalidosComValidationException() {
        assertThrows(ValidationException.class,
                () -> PageRequest.of(-1, 20, "nome", "asc", ALLOWED_SORTS, "nome"));
        assertThrows(ValidationException.class,
                () -> PageRequest.of(0, 0, "nome", "asc", ALLOWED_SORTS, "nome"));
        assertThrows(ValidationException.class,
                () -> PageRequest.of(0, 101, "nome", "asc", ALLOWED_SORTS, "nome"));
        assertThrows(ValidationException.class,
                () -> PageRequest.of(0, 20, "nome", "sideways", ALLOWED_SORTS, "nome"));
        assertThrows(ValidationException.class,
                () -> PageRequest.of(0, 20, "senha; DROP TABLE tb_usuario", "asc", ALLOWED_SORTS, "nome"));
    }

    @Test
    void pageResponseDTO_deveCalcularTotalPagesCorretamente() {
        PageResponseDTO<String> p1 = PageResponseDTO.of(List.of("a", "b"), 0, 2, 5L);
        assertEquals(3, p1.totalPages());
        assertEquals(5L, p1.totalElements());

        PageResponseDTO<String> p2 = PageResponseDTO.of(List.of("a", "b"), 0, 2, 4L);
        assertEquals(2, p2.totalPages());

        PageResponseDTO<String> vazia = PageResponseDTO.empty(0, 20);
        assertEquals(0, vazia.totalPages());
        assertEquals(0L, vazia.totalElements());
    }

    @Test
    void edicaoService_deveRejeitarIntervaloDePrecoInvertido() {
        assertThrows(ValidationException.class, () -> edicaoService.findAll(
                null, null, null, null, null, null,
                new BigDecimal("100.00"), new BigDecimal("50.00"),
                0, 20, "preco", "asc"
        ));
    }
}
