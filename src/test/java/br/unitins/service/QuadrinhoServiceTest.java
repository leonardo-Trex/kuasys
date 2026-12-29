package br.unitins.service;

import br.unitins.dto.common.PageRequest;
import br.unitins.dto.common.PageResponseDTO;
import br.unitins.dto.quadrinho.QuadrinhoCreateDTO;
import br.unitins.dto.quadrinho.QuadrinhoResponseDTO;
import br.unitins.mapper.QuadrinhoMapper;
import br.unitins.model.Quadrinho;
import br.unitins.model.enums.GeneroQuadrinho;
import br.unitins.repository.QuadrinhoRepository;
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
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class QuadrinhoServiceTest {

    @InjectMocks
    QuadrinhoServiceImpl service;

    @Mock
    QuadrinhoRepository repository;

    @Mock
    QuadrinhoMapper mapper;

    @Test
    void findAll_deveRetornarPaginaComQuadrinhosMapeados() {
        Quadrinho primeiroQuadrinho = novoQuadrinho("Watchmen", GeneroQuadrinho.ACAO);
        Quadrinho segundoQuadrinho = novoQuadrinho("Sandman", GeneroQuadrinho.FANTASIA);
        QuadrinhoResponseDTO primeiraResposta = novaResposta("Watchmen", "Ação");
        QuadrinhoResponseDTO segundaResposta = novaResposta("Sandman", "Fantasia");

        when(repository.buscarPaginado(isNull(), isNull(), any(PageRequest.class)))
                .thenReturn(new PageResult<>(List.of(primeiroQuadrinho, segundoQuadrinho), 2L));
        when(mapper.toResponseDTO(primeiroQuadrinho)).thenReturn(primeiraResposta);
        when(mapper.toResponseDTO(segundoQuadrinho)).thenReturn(segundaResposta);

        PageResponseDTO<QuadrinhoResponseDTO> resultado = service.findAll(null, null, 0, 20, null, "asc");

        assertEquals(List.of(primeiraResposta, segundaResposta), resultado.items());
        assertEquals(0, resultado.page());
        assertEquals(20, resultado.size());
        assertEquals(2L, resultado.totalElements());
        assertEquals(1, resultado.totalPages());
        verify(mapper).toResponseDTO(primeiroQuadrinho);
        verify(mapper).toResponseDTO(segundoQuadrinho);
    }

    @Test
    void findAll_deveRetornarPaginaVaziaQuandoNaoExistiremQuadrinhos() {
        when(repository.buscarPaginado(isNull(), isNull(), any(PageRequest.class)))
                .thenReturn(new PageResult<>(List.of(), 0L));

        PageResponseDTO<QuadrinhoResponseDTO> resultado = service.findAll(null, null, 0, 20, null, "asc");

        assertEquals(List.of(), resultado.items());
        assertEquals(0L, resultado.totalElements());
        assertEquals(0, resultado.totalPages());
        verifyNoMoreInteractions(mapper);
    }

    @Test
    void findById_deveRetornarQuadrinhoMapeado() {
        Quadrinho quadrinho = novoQuadrinho("Maus", GeneroQuadrinho.AVENTURA);
        QuadrinhoResponseDTO resposta = novaResposta("Maus", "Aventura");
        when(repository.findById(7L)).thenReturn(quadrinho);
        when(mapper.toResponseDTO(quadrinho)).thenReturn(resposta);

        QuadrinhoResponseDTO resultado = service.findById(7L);

        assertSame(resposta, resultado);
        verify(repository).findById(7L);
        verify(mapper).toResponseDTO(quadrinho);
    }

    @Test
    void findAll_deveFiltrarPorTituloEGenero() {
        Quadrinho quadrinho = novoQuadrinho("Batman: Ano Um", GeneroQuadrinho.ACAO);
        QuadrinhoResponseDTO resposta = novaResposta("Batman: Ano Um", "Ação");
        when(repository.buscarPaginado(eq("batman"), eq(GeneroQuadrinho.ACAO), any(PageRequest.class)))
                .thenReturn(new PageResult<>(List.of(quadrinho), 1L));
        when(mapper.toResponseDTO(quadrinho)).thenReturn(resposta);

        PageResponseDTO<QuadrinhoResponseDTO> resultado = service.findAll("batman", GeneroQuadrinho.ACAO, 0, 10, "titulo", "desc");

        assertEquals(List.of(resposta), resultado.items());
        ArgumentCaptor<PageRequest> captor = ArgumentCaptor.forClass(PageRequest.class);
        verify(repository).buscarPaginado(eq("batman"), eq(GeneroQuadrinho.ACAO), captor.capture());
        assertEquals("q.titulo", captor.getValue().jpqlSortExpression());
        assertEquals("DESC", captor.getValue().direction());
    }

    @Test
    void create_deveInstanciarPersistirERetornarOQuadrinhoCriado() {
        QuadrinhoCreateDTO dto = new QuadrinhoCreateDTO(
                "Akira",
                "Uma história cyberpunk.",
                GeneroQuadrinho.FICCAO_CIENTIFICA
        );
        QuadrinhoResponseDTO resposta = novaResposta("Akira", "Ficção Cientifica");
        when(mapper.toResponseDTO(any(Quadrinho.class))).thenReturn(resposta);

        QuadrinhoResponseDTO resultado = service.create(dto);

        assertSame(resposta, resultado);
        ArgumentCaptor<Quadrinho> captor = ArgumentCaptor.forClass(Quadrinho.class);
        verify(repository).persist(captor.capture());
        assertEquals("Akira", captor.getValue().getTitulo());
        assertEquals("Uma história cyberpunk.", captor.getValue().getSinopse());
        assertEquals(GeneroQuadrinho.FICCAO_CIENTIFICA, captor.getValue().getGenero());
        verify(mapper).toResponseDTO(captor.getValue());
    }

    @Test
    void update_deveAtualizarOsDadosDoQuadrinho() {
        Quadrinho quadrinho = novoQuadrinho("Título antigo", GeneroQuadrinho.ACAO);
        QuadrinhoCreateDTO dto = new QuadrinhoCreateDTO(
                "Título atualizado",
                "Sinopse atualizada",
                GeneroQuadrinho.TERROR
        );
        when(repository.findById(9L)).thenReturn(quadrinho);

        service.update(9L, dto);

        assertEquals("Título atualizado", quadrinho.getTitulo());
        assertEquals("Sinopse atualizada", quadrinho.getSinopse());
        assertEquals(GeneroQuadrinho.TERROR, quadrinho.getGenero());
        verify(repository).findById(9L);
        verifyNoMoreInteractions(repository);
        verifyNoMoreInteractions(mapper);
    }

    @Test
    void delete_deveExcluirQuadrinhoPeloId() {
        when(repository.deleteById(12L)).thenReturn(true);

        service.delete(12L);

        verify(repository).deleteById(12L);
        verifyNoMoreInteractions(repository);
        verifyNoMoreInteractions(mapper);
    }

    @Test
    void findByIdUpdateEDelete_devemLancarNotFoundQuandoQuadrinhoNaoExistir() {
        when(repository.findById(999L)).thenReturn(null);
        when(repository.deleteById(999L)).thenReturn(false);
        QuadrinhoCreateDTO dto = new QuadrinhoCreateDTO("Titulo", "Sinopse", GeneroQuadrinho.ACAO);

        assertThrows(NotFoundException.class, () -> service.findById(999L));
        assertThrows(NotFoundException.class, () -> service.update(999L, dto));
        assertThrows(NotFoundException.class, () -> service.delete(999L));
    }

    private Quadrinho novoQuadrinho(String titulo, GeneroQuadrinho genero) {
        return new Quadrinho(titulo, "Sinopse de " + titulo, genero);
    }

    private QuadrinhoResponseDTO novaResposta(String titulo, String genero) {
        return new QuadrinhoResponseDTO(null, titulo, "Sinopse de " + titulo, genero);
    }
}
