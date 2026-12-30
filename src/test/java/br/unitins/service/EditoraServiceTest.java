package br.unitins.service;

import br.unitins.dto.common.PageRequest;
import br.unitins.dto.common.PageResponseDTO;
import br.unitins.dto.editora.EditoraCreateDTO;
import br.unitins.dto.editora.EditoraResponseDTO;
import br.unitins.mapper.EditoraMapper;
import br.unitins.model.Editora;
import br.unitins.repository.EditoraRepository;
import br.unitins.repository.common.PageResult;
import jakarta.ws.rs.NotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EditoraServiceTest {

    @InjectMocks
    EditoraServiceImpl service;

    @Mock
    EditoraRepository repository;

    @Mock
    EditoraMapper mapper;

    @Test
    void findAll_deveRetornarPaginaComFiltroEOrdenacao() {
        Editora editora = new Editora("Panini Comics", "11.222.333/0001-81");
        EditoraResponseDTO resposta = new EditoraResponseDTO(1L, "Panini Comics", "11.222.333/0001-81");

        when(repository.buscarPaginado(eq("panini"), any(PageRequest.class)))
                .thenReturn(new PageResult<>(List.of(editora), 1L));
        when(mapper.toResponseDTO(editora)).thenReturn(resposta);

        PageResponseDTO<EditoraResponseDTO> pagina = service.findAll("panini", 0, 10, "nome", "asc");

        assertEquals(List.of(resposta), pagina.items());
        assertEquals(1L, pagina.totalElements());
        assertEquals(1, pagina.totalPages());
    }

    @Test
    void createUpdateFindByIdEDelete_devemFuncionarETratarNotFound() {
        EditoraCreateDTO createDTO = new EditoraCreateDTO("Pipoca & Nanquim", "33.000.167/0001-01");
        EditoraResponseDTO resposta = new EditoraResponseDTO(2L, createDTO.nome(), createDTO.cnpj());
        when(mapper.toResponseDTO(any(Editora.class))).thenReturn(resposta);

        assertSame(resposta, service.create(createDTO));
        ArgumentCaptor<Editora> captor = ArgumentCaptor.forClass(Editora.class);
        verify(repository).persist(captor.capture());
        assertEquals("Pipoca & Nanquim", captor.getValue().getNome());

        Editora existente = new Editora("Antiga", "11.222.333/0001-81");
        when(repository.findById(2L)).thenReturn(existente);
        assertSame(resposta, service.findById(2L));

        service.update(2L, createDTO);
        assertEquals("Pipoca & Nanquim", existente.getNome());
        assertEquals("33.000.167/0001-01", existente.getCnpj());

        when(repository.deleteById(2L)).thenReturn(true);
        service.delete(2L);
        verify(repository).deleteById(2L);

        when(repository.findById(999L)).thenReturn(null);
        when(repository.deleteById(999L)).thenReturn(false);
        assertThrows(NotFoundException.class, () -> service.findById(999L));
        assertThrows(NotFoundException.class, () -> service.update(999L, createDTO));
        assertThrows(NotFoundException.class, () -> service.delete(999L));
    }
}
