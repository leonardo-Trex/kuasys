package br.unitins.model;

import br.unitins.exceptions.ValidationException;
import br.unitins.model.enums.FuncaoCredito;
import br.unitins.model.enums.GeneroQuadrinho;
import br.unitins.model.enums.TipoCapa;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EntityRelationshipsTest {

    @Test
    void usuario_addERemoveEnderecoDevemSincronizarLadoInversoEProtegerLista() {
        Usuario usuario = new Usuario("kc-1", "João", "joao@email.com", "529.982.247-25", null);
        Endereco endereco = new Endereco("Rua A", "10", null, "Centro", "Palmas", "TO", "77000-000", true);

        usuario.addEndereco(null);
        assertTrue(usuario.getEnderecos().isEmpty());

        usuario.addEndereco(endereco);
        assertEquals(1, usuario.getEnderecos().size());
        assertSame(usuario, endereco.getUsuario());
        assertThrows(UnsupportedOperationException.class, () -> usuario.getEnderecos().clear());

        usuario.removeEndereco(endereco);
        assertTrue(usuario.getEnderecos().isEmpty());
        assertNull(endereco.getUsuario());
    }

    @Test
    void editora_addERemoveColecaoDevemSincronizarLadoInversoEProtegerLista() {
        Editora editora = new Editora("Panini", "11.222.333/0001-81");
        Colecao colecao = new Colecao("DC Black Label", "Desc", LocalDate.of(2020, 1, 1), null, editora);

        editora.addColecao(null);
        assertTrue(editora.getColecoes().isEmpty());

        editora.addColecao(colecao);
        assertEquals(1, editora.getColecoes().size());
        assertSame(editora, colecao.getEditora());
        assertThrows(UnsupportedOperationException.class, () -> editora.getColecoes().clear());

        editora.removeColecao(colecao);
        assertTrue(editora.getColecoes().isEmpty());
        assertNull(colecao.getEditora());
    }

    @Test
    void colecao_addERemoveEdicaoDevemSincronizarEValidarMesmaEditora() {
        Editora editoraA = new Editora("Panini", "11.222.333/0001-81");
        Editora editoraB = new Editora("JBC", "06.990.590/0001-23");
        Quadrinho quadrinho = new Quadrinho("Watchmen", "Clássico", GeneroQuadrinho.ACAO);

        Colecao colecaoA = new Colecao("DC Black Label", "Desc", LocalDate.of(2020, 1, 1), null, editoraA);
        Colecao colecaoB = new Colecao("Coleção JBC", "Desc", LocalDate.of(2020, 1, 1), null, editoraB);

        Edicao edicaoA = new Edicao(
                "Watchmen #1", "Desc", new BigDecimal("50.00"), 10, 1,
                null, "978-0-306-40615-7", 100, TipoCapa.CAPA_DURA, null, editoraA, quadrinho, null
        );

        assertThrows(ValidationException.class, () -> colecaoB.addEdicao(edicaoA));

        colecaoA.addEdicao(null);
        assertTrue(colecaoA.getEdicoes().isEmpty());

        colecaoA.addEdicao(edicaoA);
        assertEquals(1, colecaoA.getEdicoes().size());
        assertSame(colecaoA, edicaoA.getColecao());
        assertThrows(UnsupportedOperationException.class, () -> colecaoA.getEdicoes().clear());

        colecaoA.removeEdicao(edicaoA);
        assertTrue(colecaoA.getEdicoes().isEmpty());
        assertNull(edicaoA.getColecao());
    }

    @Test
    void quadrinho_addERemoveEdicaoECreditoDevemSincronizarLadoInverso() {
        Editora editora = new Editora("Panini", "11.222.333/0001-81");
        Quadrinho quadrinho = new Quadrinho("Watchmen", "Clássico", GeneroQuadrinho.ACAO);
        Quadrinista autor = new Quadrinista("Alan Moore", "Britânico", LocalDate.of(1953, 11, 18));

        Edicao edicao = new Edicao(
                "Watchmen #1", "Desc", new BigDecimal("50.00"), 10, 1,
                null, "978-0-306-40615-7", 100, TipoCapa.CAPA_DURA, null, editora, quadrinho, null
        );
        Credito credito = new Credito(FuncaoCredito.ROTEIRISTA, quadrinho, autor);

        quadrinho.addEdicao(edicao);
        quadrinho.addCredito(credito);
        assertEquals(1, quadrinho.getEdicoes().size());
        assertEquals(1, quadrinho.getCreditos().size());
        assertSame(quadrinho, edicao.getQuadrinho());
        assertSame(quadrinho, credito.getQuadrinho());
        assertThrows(UnsupportedOperationException.class, () -> quadrinho.getEdicoes().clear());
        assertThrows(UnsupportedOperationException.class, () -> quadrinho.getCreditos().clear());

        quadrinho.removeEdicao(edicao);
        quadrinho.removeCredito(credito);
        assertTrue(quadrinho.getEdicoes().isEmpty());
        assertTrue(quadrinho.getCreditos().isEmpty());
        assertNull(edicao.getQuadrinho());
        assertNull(credito.getQuadrinho());
    }

    @Test
    void pedido_addERemoveItemDevemSincronizarERecalcularTotal() {
        Usuario usuario = new Usuario("kc-1", "João", "joao@email.com", "529.982.247-25", null);
        Endereco endereco = new Endereco("Rua A", "10", null, "Centro", "Palmas", "TO", "77000-000", true);
        Editora editora = new Editora("Panini", "11.222.333/0001-81");
        Quadrinho quadrinho = new Quadrinho("Sandman", "Clássico", GeneroQuadrinho.FANTASIA);
        Edicao edicao = new Edicao(
                "Sandman #1", "Desc", new BigDecimal("35.00"), 10, 1,
                null, "978-0-306-40615-7", 100, TipoCapa.BROCHURA, null, editora, quadrinho, null
        );

        Pedido pedido = new Pedido(usuario, EnderecoEntrega.from(endereco));
        ItemPedido item = new ItemPedido(edicao, 2, new BigDecimal("35.00"));

        pedido.addItem(null);
        assertTrue(pedido.getItens().isEmpty());

        pedido.addItem(item);
        assertEquals(1, pedido.getItens().size());
        assertSame(pedido, item.getPedido());
        assertEquals(new BigDecimal("70.00"), pedido.getValorTotal());
        assertThrows(UnsupportedOperationException.class, () -> pedido.getItens().clear());

        pedido.removeItem(item);
        assertTrue(pedido.getItens().isEmpty());
        assertNull(item.getPedido());
        assertEquals(BigDecimal.ZERO, pedido.getValorTotal());
    }
}
