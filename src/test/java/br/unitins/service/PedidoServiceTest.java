package br.unitins.service;

import br.unitins.dto.itempedido.ItemPedidoCreateDTO;
import br.unitins.dto.pedido.PedidoCreateDTO;
import br.unitins.dto.pedido.PedidoResponseDTO;
import br.unitins.exceptions.ConflictException;
import br.unitins.exceptions.ValidationException;
import br.unitins.mapper.PedidoMapper;
import br.unitins.model.BaseEntity;
import br.unitins.model.Edicao;
import br.unitins.model.Endereco;
import br.unitins.model.ItemPedido;
import br.unitins.model.Pedido;
import br.unitins.model.Usuario;
import br.unitins.model.enums.StatusPedido;
import br.unitins.repository.EdicaoRepository;
import br.unitins.repository.EnderecoRepository;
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
import static org.junit.jupiter.api.Assertions.assertNotNull;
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
    EnderecoRepository enderecoRepository;

    @Mock
    PedidoRepository pedidoRepository;

    @Mock
    PedidoMapper pedidoMapper;

    @Test
    void createPedido_DeveCriarPedidoBaixarEstoqueEGravarSnapshotDeEndereco() {
        Usuario usuario = novoUsuario(1L, "kc-joao");
        Endereco endereco = novoEndereco(10L, usuario);
        Edicao edicao = novaEdicao("Watchmen #1", new BigDecimal("20.00"), 10);

        ItemPedidoCreateDTO item = new ItemPedidoCreateDTO(1L, 2);
        PedidoCreateDTO pedidoDTO = new PedidoCreateDTO(10L, List.of(item));
        PedidoResponseDTO resposta = novaResposta(10L, 1L, StatusPedido.PENDENTE, new BigDecimal("40.00"));

        when(currentUserService.getUsuarioAutenticado()).thenReturn(usuario);
        when(enderecoRepository.findById(10L)).thenReturn(endereco);
        doNothing().when(currentUserService).assertOwnerOrAdmin(usuario);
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
        assertEquals(8, edicao.getEstoque());
        assertNotNull(persistido.getEnderecoEntrega());
        assertEquals("Rua das Acácias", persistido.getEnderecoEntrega().getLogradouro());
    }

    @Test
    void createPedido_DeveLancarConflictQuandoEstoqueInsuficiente() {
        Usuario usuario = novoUsuario(1L, "kc-joao");
        Endereco endereco = novoEndereco(10L, usuario);
        Edicao edicao = novaEdicao("Watchmen #1", new BigDecimal("20.00"), 1);

        PedidoCreateDTO pedidoDTO = new PedidoCreateDTO(10L, List.of(new ItemPedidoCreateDTO(1L, 2)));

        when(currentUserService.getUsuarioAutenticado()).thenReturn(usuario);
        when(enderecoRepository.findById(10L)).thenReturn(endereco);
        doNothing().when(currentUserService).assertOwnerOrAdmin(usuario);
        when(edicaoRepository.findById(1L)).thenReturn(edicao);

        assertThrows(ConflictException.class, () -> pedidoService.createPedido(pedidoDTO));
        assertEquals(1, edicao.getEstoque());
        verify(pedidoRepository, never()).persist(any(Pedido.class));
    }

    @Test
    void createPedido_DeveLancarForbiddenQuandoEnderecoForDeOutroUsuario() {
        Usuario joao = novoUsuario(1L, "kc-joao");
        Usuario maria = novoUsuario(2L, "kc-maria");
        Endereco enderecoDaMaria = novoEndereco(20L, maria);
        PedidoCreateDTO pedidoDTO = new PedidoCreateDTO(20L, List.of(new ItemPedidoCreateDTO(1L, 1)));

        when(currentUserService.getUsuarioAutenticado()).thenReturn(joao);
        when(enderecoRepository.findById(20L)).thenReturn(enderecoDaMaria);
        doThrow(new ForbiddenException()).when(currentUserService).assertOwnerOrAdmin(maria);

        assertThrows(ForbiddenException.class, () -> pedidoService.createPedido(pedidoDTO));
        verify(pedidoRepository, never()).persist(any(Pedido.class));
    }

    @Test
    void createPedido_DeveLancarValidationExceptionQuandoSemItens() {
        PedidoCreateDTO pedidoVazio = new PedidoCreateDTO(10L, List.of());

        assertThrows(ValidationException.class, () -> pedidoService.createPedido(pedidoVazio));
        verify(pedidoRepository, never()).persist(any(Pedido.class));
    }

    @Test
    void createPedido_DeveLancarNotFoundQuandoEdicaoOuEnderecoNaoExistir() {
        Usuario usuario = novoUsuario(1L, "kc-joao");
        PedidoCreateDTO dtoEnderecoInexistente = new PedidoCreateDTO(999L, List.of(new ItemPedidoCreateDTO(1L, 1)));
        when(currentUserService.getUsuarioAutenticado()).thenReturn(usuario);
        when(enderecoRepository.findById(999L)).thenReturn(null);
        assertThrows(NotFoundException.class, () -> pedidoService.createPedido(dtoEnderecoInexistente));

        Endereco endereco = novoEndereco(10L, usuario);
        PedidoCreateDTO dtoEdicaoInexistente = new PedidoCreateDTO(10L, List.of(new ItemPedidoCreateDTO(999L, 1)));
        when(enderecoRepository.findById(10L)).thenReturn(endereco);
        doNothing().when(currentUserService).assertOwnerOrAdmin(usuario);
        when(edicaoRepository.findById(999L)).thenReturn(null);
        assertThrows(NotFoundException.class, () -> pedidoService.createPedido(dtoEdicaoInexistente));
    }

    @Test
    void atualizarStatus_DeveSeguirMaquinaDeEstadosERejeitarTransicoesInvalidas() {
        Usuario joao = novoUsuario(1L, "kc-joao");
        Edicao edicao = novaEdicao("Sandman", new BigDecimal("50.00"), 5);
        Pedido pedido = novoPedidoComItem(joao, edicao, 2);

        when(pedidoRepository.findById(10L)).thenReturn(pedido);
        when(pedidoMapper.toResponseDTO(pedido)).thenReturn(novaResposta(10L, 1L, StatusPedido.AGUARDANDO_PAGAMENTO, new BigDecimal("100.00")));

        // Transição inválida: pular direto para PAGO
        assertThrows(ValidationException.class, () -> pedidoService.atualizarStatus(10L, StatusPedido.PAGO));

        // Fluxo válido completo
        pedidoService.atualizarStatus(10L, StatusPedido.AGUARDANDO_PAGAMENTO);
        assertEquals(StatusPedido.AGUARDANDO_PAGAMENTO, pedido.getStatusPedido());

        pedidoService.atualizarStatus(10L, StatusPedido.PAGO);
        assertEquals(StatusPedido.PAGO, pedido.getStatusPedido());

        pedidoService.atualizarStatus(10L, StatusPedido.ENVIADO);
        assertEquals(StatusPedido.ENVIADO, pedido.getStatusPedido());

        pedidoService.atualizarStatus(10L, StatusPedido.ENTREGUE);
        assertEquals(StatusPedido.ENTREGUE, pedido.getStatusPedido());

        // Estado terminal não pode mudar nem cancelar
        assertThrows(ValidationException.class, () -> pedidoService.atualizarStatus(10L, StatusPedido.CANCELADO));
    }

    @Test
    void cancelarPedido_DeveRespeitarPapelEEstornarEstoque() {
        Usuario joao = novoUsuario(1L, "kc-joao");
        Edicao edicao = novaEdicao("Sandman", new BigDecimal("50.00"), 5);
        Pedido pedido = novoPedidoComItem(joao, edicao, 2);

        when(pedidoRepository.findById(10L)).thenReturn(pedido);
        doNothing().when(currentUserService).assertOwnerOrAdmin(joao);

        // Cliente não pode cancelar pedido já PAGO
        pedido.setStatusPedido(StatusPedido.PAGO);
        when(currentUserService.isAdmin()).thenReturn(false);
        assertThrows(ForbiddenException.class, () -> pedidoService.cancelarPedido(10L));
        assertEquals(5, edicao.getEstoque());

        // Admin pode cancelar pedido PAGO e estornar estoque
        when(currentUserService.isAdmin()).thenReturn(true);
        pedidoService.cancelarPedido(10L);
        assertEquals(StatusPedido.CANCELADO, pedido.getStatusPedido());
        assertEquals(7, edicao.getEstoque());

        // Cancelar novamente deve lançar ValidationException
        assertThrows(ValidationException.class, () -> pedidoService.cancelarPedido(10L));
    }

    @Test
    void cancelarPedidosExpirados_DeveCancelarEEstornarEstoque() {
        Usuario joao = novoUsuario(1L, "kc-joao");
        Edicao edicao = novaEdicao("Akira", new BigDecimal("100.00"), 3);
        Pedido expirado = novoPedidoComItem(joao, edicao, 2);
        LocalDateTime limite = LocalDateTime.now().minusHours(24);

        when(pedidoRepository.findExpiradosAntesDe(limite)).thenReturn(List.of(expirado));

        int totalCancelados = pedidoService.cancelarPedidosExpirados(limite);

        assertEquals(1, totalCancelados);
        assertEquals(StatusPedido.CANCELADO, expirado.getStatusPedido());
        assertEquals(5, edicao.getEstoque());
    }

    @Test
    void findByUsuario_DeveRetornarApenasPedidosDoUsuarioAutenticado() {
        Usuario joao = novoUsuario(1L, "kc-joao");
        Pedido pedido = new Pedido(joao);
        PedidoResponseDTO resposta = novaResposta(10L, 1L, StatusPedido.PENDENTE, new BigDecimal("40.00"));

        when(currentUserService.getUsuarioAutenticado()).thenReturn(joao);
        when(pedidoRepository.findByUsuarioId(1L)).thenReturn(List.of(pedido));
        when(pedidoMapper.toResponseDTOList(List.of(pedido))).thenReturn(List.of(resposta));

        List<PedidoResponseDTO> resultado = pedidoService.findByUsuario();

        assertEquals(List.of(resposta), resultado);
        verify(pedidoRepository).findByUsuarioId(1L);
    }

    @Test
    void findById_DeveRetornarPedidoQuandoForDonoOuAdminELancarErrosAdequados() {
        Usuario joao = novoUsuario(1L, "kc-joao");
        Pedido pedido = new Pedido(joao);
        PedidoResponseDTO resposta = novaResposta(10L, 1L, StatusPedido.PENDENTE, new BigDecimal("40.00"));

        when(pedidoRepository.findById(10L)).thenReturn(pedido);
        doNothing().when(currentUserService).assertOwnerOrAdmin(joao);
        when(pedidoMapper.toResponseDTO(pedido)).thenReturn(resposta);
        assertSame(resposta, pedidoService.findById(10L));

        Usuario maria = novoUsuario(2L, "kc-maria");
        Pedido pedidoMaria = new Pedido(maria);
        when(pedidoRepository.findById(20L)).thenReturn(pedidoMaria);
        doThrow(new ForbiddenException()).when(currentUserService).assertOwnerOrAdmin(maria);
        assertThrows(ForbiddenException.class, () -> pedidoService.findById(20L));

        when(pedidoRepository.findById(999L)).thenReturn(null);
        assertThrows(NotFoundException.class, () -> pedidoService.findById(999L));
    }

    private static PedidoResponseDTO novaResposta(Long id, Long usuarioId, StatusPedido status, BigDecimal total) {
        return new PedidoResponseDTO(id, usuarioId, LocalDateTime.now(), status, total, null, List.of());
    }

    private static Edicao novaEdicao(String nome, BigDecimal preco, int estoque) {
        Edicao e = new Edicao();
        e.setNome(nome);
        e.setPreco(preco);
        e.setEstoque(estoque);
        return e;
    }

    private static Pedido novoPedidoComItem(Usuario usuario, Edicao edicao, int quantidade) {
        Pedido p = new Pedido(usuario);
        ItemPedido item = new ItemPedido();
        item.setProduto(edicao);
        item.setQuantidade(quantidade);
        item.setPrecoUnitario(edicao.getPreco());
        p.addItem(item);
        p.calcularTotal();
        return p;
    }

    private static Endereco novoEndereco(Long id, Usuario usuario) {
        Endereco e = new Endereco();
        e.setLogradouro("Rua das Acácias");
        e.setNumero("120");
        e.setBairro("Centro");
        e.setCidade("Palmas");
        e.setEstado("TO");
        e.setCep("77000-000");
        e.setPrincipal(true);
        usuario.addEndereco(e);
        setId(e, id);
        return e;
    }

    private static Usuario novoUsuario(Long id, String keycloakId) {
        Usuario usuario = new Usuario(keycloakId);
        setId(usuario, id);
        return usuario;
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
