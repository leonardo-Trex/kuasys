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
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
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
        Editora editora = new Editora("Vertigo", "11.222.333/0001-81");
        Colecao emAndamento = new Colecao("Sandman", "Série", LocalDate.of(2020, 1, 1), null, editora);
        assertFalse(emAndamento.isCompleta());

        emAndamento.atualizar("Sandman", "Série", LocalDate.of(2020, 1, 1), LocalDate.of(2024, 12, 1), editora);
        assertTrue(emAndamento.isCompleta());
    }

    @Test
    void create_deveAssociarEditoraEPersistir() {
        ColecaoCreateDTO dto = new ColecaoCreateDTO(
                "Sandman", "Série clássica", 1L, LocalDate.of(1989, 1, 1), LocalDate.of(1996, 3, 1)
        );
        Editora editora = new Editora("Vertigo", "11.222.333/0001-81");
        ColecaoResponseDTO resposta = new ColecaoResponseDTO(
                10L, dto.nome(), dto.descricao(), dto.dataInicioPublicacao(), dto.dataFimPublicacao(),
                true, new EditoraResumoDTO(1L, "Vertigo"), List.of()
        );

        when(editoraRepository.findById(1L)).thenReturn(editora);
        when(mapper.toResponseDTO(any(Colecao.class))).thenReturn(resposta);

        ColecaoResponseDTO resultado = service.create(dto);

        assertSame(resposta, resultado);
        ArgumentCaptor<Colecao> captor = ArgumentCaptor.forClass(Colecao.class);
        verify(repository).persist(captor.capture());
        assertSame(editora, captor.getValue().getEditora());
        assertTrue(captor.getValue().isCompleta());
    }

    @Test
    void createEUpdate_devemLancarValidationExceptionQuandoDataFimAnteriorADataInicio() {
        Editora editora = new Editora("Vertigo", "11.222.333/0001-81");
        ColecaoCreateDTO dtoInvalido = new ColecaoCreateDTO(
                "Série", "Desc", 1L, LocalDate.of(2024, 1, 1), LocalDate.of(2020, 1, 1)
        );

        when(editoraRepository.findById(1L)).thenReturn(editora);
        assertThrows(ValidationException.class, () -> service.create(dtoInvalido));

        Colecao existente = new Colecao("Série", "Desc", LocalDate.of(2020, 1, 1), null, editora);
        when(repository.findById(1L)).thenReturn(existente);
        assertThrows(ValidationException.class, () -> service.update(1L, dtoInvalido));
    }

    @Test
    void findByIdCreateUpdateEDelete_devemLancarNotFoundQuandoRecursoNaoExistir() {
        ColecaoCreateDTO dto = new ColecaoCreateDTO("Série", "Desc", 99L, LocalDate.of(2020, 1, 1), null);
        when(editoraRepository.findById(99L)).thenReturn(null);
        when(repository.findByIdComAssociacoes(999L)).thenReturn(null);
        when(repository.findById(999L)).thenReturn(null);
        when(repository.deleteById(999L)).thenReturn(false);

        assertThrows(NotFoundException.class, () -> service.create(dto));
        assertThrows(NotFoundException.class, () -> service.findById(999L));
        assertThrows(NotFoundException.class, () -> service.update(999L, dto));
        assertThrows(NotFoundException.class, () -> service.delete(999L));
    }
}
