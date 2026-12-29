package br.unitins.service;

import br.unitins.dto.carrinho.CarrinhoCheckoutDTO;
import br.unitins.dto.carrinho.CarrinhoItemRequestDTO;
import br.unitins.dto.carrinho.CarrinhoItemUpdateDTO;
import br.unitins.dto.carrinho.CarrinhoResponseDTO;
import br.unitins.dto.pedido.PedidoCreateDTO;
import br.unitins.dto.pedido.PedidoResponseDTO;
import br.unitins.exceptions.ConflictException;
import br.unitins.exceptions.ValidationException;
import br.unitins.model.Edicao;
import br.unitins.model.Editora;
import br.unitins.model.Quadrinho;
import br.unitins.model.enums.GeneroQuadrinho;
import br.unitins.model.enums.StatusPedido;
import br.unitins.model.enums.TipoCapa;
import br.unitins.repository.CarrinhoRepository;
import br.unitins.repository.EdicaoRepository;
import br.unitins.security.CurrentUserService;
import br.unitins.service.interfaces.PedidoService;
import jakarta.ws.rs.NotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CarrinhoServiceTest {

    @InjectMocks
    CarrinhoServiceImpl service;

    @Mock
    CarrinhoRepository carrinhoRepository;

    @Mock
    EdicaoRepository edicaoRepository;

    @Mock
    CurrentUserService currentUserService;

    @Mock
    PedidoService pedidoService;

    @BeforeEach
    void setup() {
        lenient().when(currentUserService.getKeycloakId()).thenReturn("kc-joao");
    }

    @Test
    void buscarCarrinho_deveResolverPrecosVigentesELimparEdicoesOrfas() {
        Map<Long, Integer> itens = new LinkedHashMap<>();
        itens.put(1L, 2);
        itens.put(999L, 1);

        Edicao edicao = novaEdicao("Watchmen #1", new BigDecimal("45.00"), 10);
        when(carrinhoRepository.findItens("kc-joao")).thenReturn(itens);
        when(edicaoRepository.findById(1L)).thenReturn(edicao);
        when(edicaoRepository.findById(999L)).thenReturn(null);

        CarrinhoResponseDTO resposta = service.buscarCarrinho();

        assertEquals(1, resposta.itens().size());
        assertEquals(2, resposta.totalItens());
        assertEquals(new BigDecimal("90.00"), resposta.valorTotal());
        assertEquals("Watchmen #1", resposta.itens().get(0).nomeEdicao());
        verify(carrinhoRepository).removeItem("kc-joao", 999L);
    }

    @Test
    void adicionarItem_deveSomarQuantidadeExistenteEValidarEstoque() {
        Edicao edicao = novaEdicao("Sandman", new BigDecimal("50.00"), 5);
        when(edicaoRepository.findById(1L)).thenReturn(edicao);
        when(carrinhoRepository.getQuantidade("kc-joao", 1L)).thenReturn(2);
        when(carrinhoRepository.findItens("kc-joao")).thenReturn(Map.of(1L, 4));

        CarrinhoResponseDTO resposta = service.adicionarItem(new CarrinhoItemRequestDTO(1L, 2));

        verify(carrinhoRepository).putItem("kc-joao", 1L, 4);
        assertEquals(4, resposta.totalItens());

        // Tentar adicionar mais 2 (total 6 > estoque 5) deve lançar 409 Conflict
        when(carrinhoRepository.getQuantidade("kc-joao", 1L)).thenReturn(4);
        assertThrows(ConflictException.class, () -> service.adicionarItem(new CarrinhoItemRequestDTO(1L, 2)));
    }

    @Test
    void atualizarQuantidade_deveValidarExistenciaNoCarrinhoEEstoque() {
        when(carrinhoRepository.getQuantidade("kc-joao", 99L)).thenReturn(0);
        assertThrows(NotFoundException.class, () -> service.atualizarQuantidade(99L, new CarrinhoItemUpdateDTO(2)));

        Edicao edicao = novaEdicao("Akira", new BigDecimal("80.00"), 3);
        when(carrinhoRepository.getQuantidade("kc-joao", 1L)).thenReturn(1);
        when(edicaoRepository.findById(1L)).thenReturn(edicao);
        assertThrows(ConflictException.class, () -> service.atualizarQuantidade(1L, new CarrinhoItemUpdateDTO(5)));

        when(carrinhoRepository.findItens("kc-joao")).thenReturn(Map.of(1L, 3));
        CarrinhoResponseDTO resposta = service.atualizarQuantidade(1L, new CarrinhoItemUpdateDTO(3));
        verify(carrinhoRepository).putItem("kc-joao", 1L, 3);
        assertEquals(3, resposta.totalItens());
    }

    @Test
    void finalizarCheckout_deveCriarPedidoELimparRedisApenasAposSucesso() {
        when(carrinhoRepository.findItens("kc-joao")).thenReturn(Map.of());
        assertThrows(ValidationException.class, () -> service.finalizarCheckout(new CarrinhoCheckoutDTO(10L)));

        Map<Long, Integer> itens = Map.of(1L, 2);
        PedidoResponseDTO pedidoCriado = new PedidoResponseDTO(
                100L, 1L, LocalDateTime.now(), StatusPedido.PENDENTE, new BigDecimal("90.00"), null, List.of()
        );
        when(carrinhoRepository.findItens("kc-joao")).thenReturn(itens);
        when(pedidoService.createPedido(any(PedidoCreateDTO.class))).thenReturn(pedidoCriado);

        PedidoResponseDTO resultado = service.finalizarCheckout(new CarrinhoCheckoutDTO(10L));

        assertSame(pedidoCriado, resultado);
        ArgumentCaptor<PedidoCreateDTO> captor = ArgumentCaptor.forClass(PedidoCreateDTO.class);
        verify(pedidoService).createPedido(captor.capture());
        assertEquals(10L, captor.getValue().enderecoId());
        assertEquals(1, captor.getValue().itens().size());
        verify(carrinhoRepository).clear("kc-joao");
    }

    @Test
    void finalizarCheckout_naoDeveLimparRedisQuandoCriacaoDoPedidoFalhar() {
        when(carrinhoRepository.findItens("kc-joao")).thenReturn(Map.of(1L, 2));
        when(pedidoService.createPedido(any(PedidoCreateDTO.class))).thenThrow(new ConflictException("Estoque insuficiente"));

        assertThrows(ConflictException.class, () -> service.finalizarCheckout(new CarrinhoCheckoutDTO(10L)));
        verify(carrinhoRepository, never()).clear("kc-joao");
    }

    private static Edicao novaEdicao(String nome, BigDecimal preco, int estoque) {
        Editora editora = new Editora("Panini", "11.222.333/0001-81");
        Quadrinho quadrinho = new Quadrinho(nome, "Sinopse", GeneroQuadrinho.ACAO);
        return new Edicao(
                nome, "Descrição", preco, estoque, 1,
                null, "978-0-306-40615-7", 100,
                TipoCapa.BROCHURA, "17x26", editora, quadrinho, null
        );
    }
}
