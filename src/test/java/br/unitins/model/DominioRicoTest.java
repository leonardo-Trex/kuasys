package br.unitins.model;

import br.unitins.exceptions.ConflictException;
import br.unitins.exceptions.ValidationException;
import br.unitins.model.enums.FuncaoCredito;
import br.unitins.model.enums.GeneroQuadrinho;
import br.unitins.model.enums.Perfil;
import br.unitins.model.enums.StatusPedido;
import br.unitins.model.enums.TipoCapa;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DominioRicoTest {

    @Test
    void enums_devemResolverIdsValidosRetornarNullParaNullELancarExcecaoParaCodigoInvalido() {
        assertEquals(GeneroQuadrinho.ACAO, GeneroQuadrinho.valueOf(1L));
        assertNull(GeneroQuadrinho.valueOf((Long) null));
        assertThrows(ValidationException.class, () -> GeneroQuadrinho.valueOf(99L));

        assertEquals(TipoCapa.CAPA_DURA, TipoCapa.valueOf(2L));
        assertNull(TipoCapa.valueOf((Long) null));
        assertThrows(ValidationException.class, () -> TipoCapa.valueOf(99L));

        assertEquals(StatusPedido.PAGO, StatusPedido.valueOf(3L));
        assertNull(StatusPedido.valueOf((Long) null));
        assertThrows(ValidationException.class, () -> StatusPedido.valueOf(99L));

        assertEquals(Perfil.ADMIN, Perfil.valueOf(1L));
        assertNull(Perfil.valueOf((Long) null));
        assertThrows(ValidationException.class, () -> Perfil.valueOf(99L));

        assertEquals(FuncaoCredito.COLORISTA, FuncaoCredito.valueOf(4L));
        assertNull(FuncaoCredito.valueOf((Long) null));
        assertThrows(ValidationException.class, () -> FuncaoCredito.valueOf(99L));
    }

    @Test
    void produtoEEdicao_devemProtegerInvariantesEValidarOperacoesSemanticas() {
        Editora editoraA = new Editora("Panini", "11.222.333/0001-81");
        Editora editoraB = new Editora("Pipoca & Nanquim", "22.333.444/0001-00");
        Quadrinho quadrinho = new Quadrinho("Watchmen", "Clássico", GeneroQuadrinho.ACAO);
        Colecao colecaoB = new Colecao("Série B", "Desc", LocalDate.of(2020, 1, 1), null, editoraB);

        // Editora diferente da coleção -> bloqueado no construtor da Edicao
        assertThrows(ValidationException.class, () -> new Edicao(
                "Watchmen #1", "Desc", new BigDecimal("50.00"), 10, 1,
                LocalDate.of(2020, 1, 1), "978-0-306-40615-7", 100,
                TipoCapa.CAPA_DURA, "17x26", editoraA, quadrinho, colecaoB
        ));

        // Preço <= 0, estoque < 0, número <= 0
        assertThrows(ValidationException.class, () -> new Edicao(
                "Watchmen #1", "Desc", BigDecimal.ZERO, 10, 1,
                null, "978-0-306-40615-7", 100,
                TipoCapa.BROCHURA, null, editoraA, quadrinho, null
        ));
        assertThrows(ValidationException.class, () -> new Edicao(
                "Watchmen #1", "Desc", new BigDecimal("50.00"), -1, 1,
                null, "978-0-306-40615-7", 100,
                TipoCapa.BROCHURA, null, editoraA, quadrinho, null
        ));
        assertThrows(ValidationException.class, () -> new Edicao(
                "Watchmen #1", "Desc", new BigDecimal("50.00"), 5, 0,
                null, "978-0-306-40615-7", 100,
                TipoCapa.BROCHURA, null, editoraA, quadrinho, null
        ));

        Edicao edicao = new Edicao(
                "Watchmen #1", "Desc", new BigDecimal("50.00"), 5, 1,
                LocalDate.of(2020, 1, 1), "978-0-306-40615-7", 100,
                TipoCapa.CAPA_DURA, "17x26", editoraA, quadrinho, null
        );

        edicao.alterarPreco(new BigDecimal("65.00"));
        assertEquals(new BigDecimal("65.00"), edicao.getPreco());
        assertThrows(ValidationException.class, () -> edicao.alterarPreco(BigDecimal.ZERO));

        edicao.ajustarEstoque(10);
        assertEquals(10, edicao.getEstoque());
        assertThrows(ValidationException.class, () -> edicao.ajustarEstoque(-2));

        edicao.baixarEstoque(4);
        assertEquals(6, edicao.getEstoque());
        assertThrows(ConflictException.class, () -> edicao.baixarEstoque(7));

        edicao.estornarEstoque(2);
        assertEquals(8, edicao.getEstoque());
        assertThrows(ValidationException.class, () -> edicao.estornarEstoque(0));

        assertThrows(ValidationException.class, () -> edicao.vincularColecao(colecaoB));
    }

    @Test
    void pedidoEItemPedido_devemGarantirInvariantesERecalcularTotalAutomaticamente() {
        Usuario usuario = new Usuario("kc-1", "João", "joao@email.com", "529.982.247-25", null);
        Endereco endereco = new Endereco("Rua A", "10", null, "Centro", "Palmas", "TO", "77000-000", true);
        EnderecoEntrega entrega = EnderecoEntrega.from(endereco);

        assertThrows(ValidationException.class, () -> new Pedido(null, entrega));
        assertThrows(ValidationException.class, () -> new Pedido(usuario, null));

        Editora editora = new Editora("Panini", "11.222.333/0001-81");
        Quadrinho quadrinho = new Quadrinho("Sandman", "Clássico", GeneroQuadrinho.FANTASIA);
        Edicao edicao = new Edicao(
                "Sandman #1", "Desc", new BigDecimal("40.00"), 10, 1,
                null, "978-0-306-40615-7", 100, TipoCapa.BROCHURA, null, editora, quadrinho, null
        );

        assertThrows(ValidationException.class, () -> new ItemPedido(null, 1, new BigDecimal("40.00")));
        assertThrows(ValidationException.class, () -> new ItemPedido(edicao, 0, new BigDecimal("40.00")));
        assertThrows(ValidationException.class, () -> new ItemPedido(edicao, 1, BigDecimal.ZERO));

        Pedido pedido = new Pedido(usuario, entrega);
        assertEquals(BigDecimal.ZERO, pedido.getValorTotal());

        ItemPedido item = pedido.adicionarItem(edicao, 3);
        assertEquals(new BigDecimal("120.00"), pedido.getValorTotal());
        assertSame(pedido, item.getPedido());

        // Após avançar de PENDENTE, não permite mais alterar itens
        pedido.avancarStatus(StatusPedido.AGUARDANDO_PAGAMENTO);
        assertThrows(ValidationException.class, () -> pedido.adicionarItem(edicao, 1));
        assertThrows(ValidationException.class, () -> pedido.removeItem(item));
    }

    @Test
    void colecaoCreditoEnderecoEUsuario_devemValidarInvariantesEMetodosSemanticos() {
        Editora editora = new Editora("Vertigo", "11.222.333/0001-81");
        assertThrows(ValidationException.class, () -> new Colecao(
                "Sandman", "Desc", LocalDate.of(2024, 1, 1), LocalDate.of(2020, 1, 1), editora
        ));
        assertThrows(ValidationException.class, () -> new Colecao(
                "Sandman", "Desc", LocalDate.of(2020, 1, 1), null, null
        ));

        Quadrinho quadrinho = new Quadrinho("Sandman", "Desc", GeneroQuadrinho.FANTASIA);
        Quadrinista autor = new Quadrinista("Neil Gaiman", "Britânico", LocalDate.of(1960, 11, 10));
        assertThrows(ValidationException.class, () -> new Credito(null, quadrinho, autor));
        assertThrows(ValidationException.class, () -> new Credito(FuncaoCredito.ROTEIRISTA, null, autor));
        assertThrows(ValidationException.class, () -> new Credito(FuncaoCredito.ROTEIRISTA, quadrinho, null));

        Endereco endereco = new Endereco("Rua A", "10", null, "Centro", "Palmas", "TO", "77000-000", false);
        assertFalse(endereco.getPrincipal());
        endereco.marcarComoPrincipal();
        assertTrue(endereco.getPrincipal());
        endereco.desmarcarComoPrincipal();
        assertFalse(endereco.getPrincipal());

        Usuario usuario = new Usuario("kc-1", "Maria", "maria@email.com", "529.982.247-25", null);
        assertTrue(usuario.getAtivo());
        usuario.desativar();
        assertFalse(usuario.getAtivo());
        usuario.ativar();
        assertTrue(usuario.getAtivo());
        assertThrows(ValidationException.class, () -> new Usuario(" ", "Maria", "maria@email.com", "529.982.247-25", null));
    }
}
