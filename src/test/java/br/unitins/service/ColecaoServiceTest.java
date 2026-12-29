package br.unitins.service;

import br.unitins.dto.colecao.ColecaoCreateDTO;
import br.unitins.dto.colecao.ColecaoResponseDTO;
import br.unitins.dto.editora.EditoraResumoDTO;
import br.unitins.exceptions.ValidationException;
import br.unitins.mapper.ColecaoMapper;
import br.unitins.model.Colecao;
import br.unitins.model.Editora;
import br.unitins.repository.ColecaoRepository;
import br.unitins.repository.EditoraRepository;
import jakarta.ws.rs.NotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ColecaoServiceTest {

    @InjectMocks
    ColecaoServiceImpl service;

    @Mock
    ColecaoRepository repository;

    @Mock
    EditoraRepository editoraRepository;

    @Mock
    ColecaoMapper mapper;

    @Test
    void colecaoIsCompletaDeveRefletirPresencaDeDataFimPublicacao() {
        Colecao emAndamento = new Colecao();
        emAndamento.setDataInicioPublicacao(LocalDate.of(2020, 1, 1));
        assertFalse(emAndamento.isCompleta());

        emAndamento.setDataFimPublicacao(LocalDate.of(2024, 12, 1));
        assertTrue(emAndamento.isCompleta());
    }

    @Test
    void create_deveAssociarEditoraEPersistir() {
        ColecaoCreateDTO dto = new ColecaoCreateDTO(
                "Sandman", "Série clássica", 1L, LocalDate.of(1989, 1, 1), LocalDate.of(1996, 3, 1)
        );
        Editora editora = new Editora();
        Colecao colecao = new Colecao();
        ColecaoResponseDTO resposta = new ColecaoResponseDTO(
                10L, dto.nome(), dto.descricao(), dto.dataInicioPublicacao(), dto.dataFimPublicacao(),
                true, new EditoraResumoDTO(1L, "Vertigo"), List.of()
        );

        when(editoraRepository.findById(1L)).thenReturn(editora);
        when(mapper.toEntity(dto)).thenReturn(colecao);
        when(mapper.toResponseDTO(colecao)).thenReturn(resposta);

        ColecaoResponseDTO resultado = service.create(dto);

        assertSame(resposta, resultado);
        assertSame(editora, colecao.getEditora());
        verify(repository).persist(colecao);
    }

    @Test
    void createEUpdate_devemLancarValidationExceptionQuandoDataFimAnteriorADataInicio() {
        ColecaoCreateDTO dtoInvalido = new ColecaoCreateDTO(
                "Série", "Desc", 1L, LocalDate.of(2024, 1, 1), LocalDate.of(2020, 1, 1)
        );

        assertThrows(ValidationException.class, () -> service.create(dtoInvalido));

        when(repository.findById(1L)).thenReturn(new Colecao());
        assertThrows(ValidationException.class, () -> service.update(1L, dtoInvalido));
    }

    @Test
    void findByIdCreateUpdateEDelete_devemLancarNotFoundQuandoRecursoNaoExistir() {
        ColecaoCreateDTO dto = new ColecaoCreateDTO("Série", "Desc", 99L, LocalDate.of(2020, 1, 1), null);
        when(editoraRepository.findById(99L)).thenReturn(null);
        when(repository.findById(999L)).thenReturn(null);
        when(repository.deleteById(999L)).thenReturn(false);

        assertThrows(NotFoundException.class, () -> service.create(dto));
        assertThrows(NotFoundException.class, () -> service.findById(999L));
        assertThrows(NotFoundException.class, () -> service.update(999L, dto));
        assertThrows(NotFoundException.class, () -> service.delete(999L));
    }
}
