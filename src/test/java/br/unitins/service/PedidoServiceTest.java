package br.unitins.service;

import br.unitins.dto.itempedido.ItemPedidoCreateDTO;
import br.unitins.dto.pedido.PedidoCreateDTO;
import br.unitins.dto.pedido.PedidoResponseDTO;
import br.unitins.exceptions.ValidationException;
import br.unitins.mapper.PedidoMapper;
import br.unitins.model.BaseEntity;
import br.unitins.model.Edicao;
import br.unitins.model.Pedido;
import br.unitins.model.Usuario;
import br.unitins.model.enums.StatusPedido;
import br.unitins.repository.EdicaoRepository;
import br.unitins.repository.PedidoRepository;
import br.unitins.security.CurrentUserService;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.NotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class PedidoServiceTest {

    @InjectMocks
    PedidoServiceImpl pedidoService;

    @Mock
    CurrentUserService currentUserService;

    @Mock
    EdicaoRepository edicaoRepository;

    @Mock
    PedidoRepository pedidoRepository;

    @Mock
    PedidoMapper pedidoMapper;

    @Test
    void createPedido_DeveCriarPedidoParaUsuarioAutenticadoComTotalCalculado() {
        Usuario usuario = novoUsuario(1L, "kc-joao");
        Edicao edicao = new Edicao();
        edicao.setPreco(new BigDecimal("20.00"));

        ItemPedidoCreateDTO item = new ItemPedidoCreateDTO(1L, 2);
        PedidoCreateDTO pedidoDTO = new PedidoCreateDTO(List.of(item));
        PedidoResponseDTO resposta = new PedidoResponseDTO(
                10L, 1L, LocalDateTime.now(), StatusPedido.PENDENTE, new BigDecimal("40.00"), List.of()
        );

        when(currentUserService.getUsuarioAutenticado()).thenReturn(usuario);
        when(edicaoRepository.findById(1L)).thenReturn(edicao);
        when(pedidoMapper.toResponseDTO(any(Pedido.class))).thenReturn(resposta);

        PedidoResponseDTO resultado = pedidoService.createPedido(pedidoDTO);

        assertSame(resposta, resultado);
        ArgumentCaptor<Pedido> pedidoCaptor = ArgumentCaptor.forClass(Pedido.class);
        verify(pedidoRepository).persist(pedidoCaptor.capture());
        Pedido persistido = pedidoCaptor.getValue();
        assertSame(usuario, persistido.getUsuario());
        assertEquals(new BigDecimal("40.00"), persistido.getValorTotal());
        assertEquals(1, persistido.getItens().size());
    }

    @Test
    void createPedido_DeveLancarValidationExceptionQuandoSemItens() {
        PedidoCreateDTO pedidoVazio = new PedidoCreateDTO(List.of());

        assertThrows(ValidationException.class, () -> pedidoService.createPedido(pedidoVazio));
        verify(pedidoRepository, never()).persist(any(Pedido.class));
    }

    @Test
    void createPedido_DeveLancarNotFoundQuandoEdicaoNaoExistir() {
        Usuario usuario = novoUsuario(1L, "kc-joao");
        PedidoCreateDTO pedidoDTO = new PedidoCreateDTO(List.of(new ItemPedidoCreateDTO(999L, 1)));

        when(currentUserService.getUsuarioAutenticado()).thenReturn(usuario);
        when(edicaoRepository.findById(999L)).thenReturn(null);

        assertThrows(NotFoundException.class, () -> pedidoService.createPedido(pedidoDTO));
        verify(pedidoRepository, never()).persist(any(Pedido.class));
    }

    @Test
    void findByUsuario_DeveRetornarApenasPedidosDoUsuarioAutenticado() {
        Usuario joao = novoUsuario(1L, "kc-joao");
        Pedido pedido = new Pedido(joao);
        PedidoResponseDTO resposta = new PedidoResponseDTO(
                10L, 1L, LocalDateTime.now(), StatusPedido.PENDENTE, new BigDecimal("40.00"), List.of()
        );

        when(currentUserService.getUsuarioAutenticado()).thenReturn(joao);
        when(pedidoRepository.findByUsuarioId(1L)).thenReturn(List.of(pedido));
        when(pedidoMapper.toResponseDTOList(List.of(pedido))).thenReturn(List.of(resposta));

        List<PedidoResponseDTO> resultado = pedidoService.findByUsuario();

        assertEquals(List.of(resposta), resultado);
        verify(pedidoRepository).findByUsuarioId(1L);
    }

    @Test
    void findById_DeveRetornarPedidoQuandoForDonoOuAdmin() {
        Usuario joao = novoUsuario(1L, "kc-joao");
        Pedido pedido = new Pedido(joao);
        PedidoResponseDTO resposta = new PedidoResponseDTO(
                10L, 1L, LocalDateTime.now(), StatusPedido.PENDENTE, new BigDecimal("40.00"), List.of()
        );

        when(pedidoRepository.findById(10L)).thenReturn(pedido);
        doNothing().when(currentUserService).assertOwnerOrAdmin(joao);
        when(pedidoMapper.toResponseDTO(pedido)).thenReturn(resposta);

        assertSame(resposta, pedidoService.findById(10L));
        verify(currentUserService).assertOwnerOrAdmin(joao);
    }

    @Test
    void findById_DeveLancarForbiddenQuandoPedidoForDeOutroUsuario() {
        Usuario maria = novoUsuario(2L, "kc-maria");
        Pedido pedidoDaMaria = new Pedido(maria);

        when(pedidoRepository.findById(20L)).thenReturn(pedidoDaMaria);
        doThrow(new ForbiddenException()).when(currentUserService).assertOwnerOrAdmin(maria);

        assertThrows(ForbiddenException.class, () -> pedidoService.findById(20L));
        verify(pedidoMapper, never()).toResponseDTO(any());
    }

    @Test
    void findById_DeveLancarNotFoundQuandoPedidoNaoExistir() {
        when(pedidoRepository.findById(999L)).thenReturn(null);

        assertThrows(NotFoundException.class, () -> pedidoService.findById(999L));
    }

    private static Usuario novoUsuario(Long id, String keycloakId) {
        Usuario usuario = new Usuario(keycloakId);
        try {
            Field idField = BaseEntity.class.getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(usuario, id);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
        return usuario;
    }
}
