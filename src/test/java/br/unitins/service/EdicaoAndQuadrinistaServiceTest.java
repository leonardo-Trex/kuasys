package br.unitins.service;

import br.unitins.dto.edicao.EdicaoCreateDTO;
import br.unitins.dto.quadrinista.QuadrinistaCreateDTO;
import br.unitins.exceptions.ValidationException;
import br.unitins.mapper.EdicaoMapper;
import br.unitins.mapper.QuadrinistaMapper;
import br.unitins.model.BaseEntity;
import br.unitins.model.Colecao;
import br.unitins.model.Edicao;
import br.unitins.model.Editora;
import br.unitins.model.Quadrinho;
import br.unitins.model.Quadrinista;
import br.unitins.model.enums.TipoCapa;
import br.unitins.repository.ColecaoRepository;
import br.unitins.repository.EdicaoRepository;
import br.unitins.repository.EditoraRepository;
import br.unitins.repository.QuadrinhoRepository;
import br.unitins.repository.QuadrinistaRepository;
import jakarta.ws.rs.NotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EdicaoAndQuadrinistaServiceTest {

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

    @Mock
    EdicaoMapper edicaoMapper;

    @InjectMocks
    QuadrinistaServiceImpl quadrinistaService;

    @Mock
    QuadrinistaRepository quadrinistaRepository;

    @Mock
    QuadrinistaMapper quadrinistaMapper;

    @Test
    void edicaoCreate_deveLancarValidationExceptionQuandoTipoCapaInvalido() {
        EdicaoCreateDTO dto = novaEdicaoDTO(999L, null, 1L, 1L, 10);

        assertThrows(ValidationException.class, () -> edicaoService.create(dto));
    }

    @Test
    void edicaoCreate_deveLancarNotFoundQuandoEditoraOuQuadrinhoOuColecaoNaoExistirem() {
        when(editoraRepository.findById(1L)).thenReturn(null);
        assertThrows(NotFoundException.class, () -> edicaoService.create(novaEdicaoDTO(1L, null, 1L, 1L, 10)));

        when(editoraRepository.findById(1L)).thenReturn(new Editora());
        when(quadrinhoRepository.findById(1L)).thenReturn(null);
        assertThrows(NotFoundException.class, () -> edicaoService.create(novaEdicaoDTO(1L, null, 1L, 1L, 10)));

        when(quadrinhoRepository.findById(1L)).thenReturn(new Quadrinho());
        when(colecaoRepository.findById(5L)).thenReturn(null);
        assertThrows(NotFoundException.class, () -> edicaoService.create(novaEdicaoDTO(1L, 5L, 1L, 1L, 10)));
    }

    @Test
    void edicaoUpdate_deveAtualizarEstoqueEPermitirColecaoNula() {
        Edicao edicao = new Edicao();
        Editora editora = new Editora();
        Quadrinho quadrinho = new Quadrinho();
        EdicaoCreateDTO dto = novaEdicaoDTO(2L, null, 1L, 1L, 42);

        when(edicaoRepository.findById(10L)).thenReturn(edicao);
        when(editoraRepository.findById(1L)).thenReturn(editora);
        when(quadrinhoRepository.findById(1L)).thenReturn(quadrinho);

        edicaoService.update(10L, dto);

        assertEquals(42, edicao.getEstoque());
        assertEquals(TipoCapa.CAPA_DURA, edicao.getTipoCapa());
        assertNull(edicao.getColecao());
    }

    @Test
    void edicaoCreateEUpdate_devemValidarConsistenciaEntreEditoraDaEdicaoEDaColecao() {
        Editora editoraA = new Editora();
        setId(editoraA, 1L);
        Editora editoraB = new Editora();
        setId(editoraB, 2L);

        Colecao colecaoDaEditoraB = new Colecao();
        setId(colecaoDaEditoraB, 5L);
        colecaoDaEditoraB.setEditora(editoraB);

        Colecao colecaoDaEditoraA = new Colecao();
        setId(colecaoDaEditoraA, 6L);
        colecaoDaEditoraA.setEditora(editoraA);

        Quadrinho quadrinho = new Quadrinho();
        Edicao edicao = new Edicao();

        when(editoraRepository.findById(1L)).thenReturn(editoraA);
        when(quadrinhoRepository.findById(1L)).thenReturn(quadrinho);
        when(colecaoRepository.findById(5L)).thenReturn(colecaoDaEditoraB);
        when(colecaoRepository.findById(6L)).thenReturn(colecaoDaEditoraA);
        when(edicaoRepository.findById(10L)).thenReturn(edicao);
        when(edicaoMapper.toEntity(org.mockito.ArgumentMatchers.any())).thenReturn(new Edicao());

        // Editora diferente da coleção -> ValidationException em create e update
        assertThrows(ValidationException.class, () -> edicaoService.create(novaEdicaoDTO(1L, 5L, 1L, 1L, 10)));
        assertThrows(ValidationException.class, () -> edicaoService.update(10L, novaEdicaoDTO(1L, 5L, 1L, 1L, 10)));

        // Mesma editora da coleção -> permitido
        edicaoService.create(novaEdicaoDTO(1L, 6L, 1L, 1L, 10));
        edicaoService.update(10L, novaEdicaoDTO(1L, 6L, 1L, 1L, 10));
        assertEquals(colecaoDaEditoraA, edicao.getColecao());
    }

    @Test
    void quadrinistaUpdate_deveAtualizarCamposOuLancarNotFound() {
        Quadrinista quadrinista = new Quadrinista();
        QuadrinistaCreateDTO dto = new QuadrinistaCreateDTO("Alan Moore", "Britânico", LocalDate.of(1953, 11, 18));

        when(quadrinistaRepository.findById(1L)).thenReturn(quadrinista);
        quadrinistaService.update(1L, dto);

        assertEquals("Alan Moore", quadrinista.getNome());
        assertEquals("Britânico", quadrinista.getNacionalidade());
        assertEquals(LocalDate.of(1953, 11, 18), quadrinista.getDataNascimento());

        when(quadrinistaRepository.findById(999L)).thenReturn(null);
        assertThrows(NotFoundException.class, () -> quadrinistaService.update(999L, dto));

        when(quadrinistaRepository.deleteById(1L)).thenReturn(true);
        quadrinistaService.delete(1L);
        verify(quadrinistaRepository).deleteById(1L);
    }

    private static EdicaoCreateDTO novaEdicaoDTO(Long tipoCapaId, Long colecaoId, Long editoraId, Long quadrinhoId, Integer estoque) {
        return new EdicaoCreateDTO(
                "Watchmen #1",
                "Edição especial",
                new BigDecimal("89.90"),
                1,
                LocalDate.of(2020, 1, 1),
                "978-0-306-40615-7",
                500,
                tipoCapaId,
                "17x26",
                colecaoId,
                editoraId,
                quadrinhoId,
                estoque
        );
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
