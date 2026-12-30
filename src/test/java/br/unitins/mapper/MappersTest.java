package br.unitins.mapper;

import br.unitins.dto.colecao.ColecaoResponseDTO;
import br.unitins.dto.colecao.ColecaoResumoDTO;
import br.unitins.dto.credito.CreditoResponseDTO;
import br.unitins.dto.edicao.EdicaoResponseDTO;
import br.unitins.dto.edicao.EdicaoResumoDTO;
import br.unitins.dto.editora.EditoraResponseDTO;
import br.unitins.dto.endereco.EnderecoResponseDTO;
import br.unitins.dto.pedido.PedidoResponseDTO;
import br.unitins.dto.quadrinho.QuadrinhoResponseDTO;
import br.unitins.dto.quadrinho.QuadrinhoResumoDTO;
import br.unitins.dto.quadrinista.QuadrinistaResponseDTO;
import br.unitins.dto.usuario.UsuarioCreateDTO;
import br.unitins.dto.usuario.UsuarioResponseDTO;
import br.unitins.model.BaseEntity;
import br.unitins.model.Colecao;
import br.unitins.model.Credito;
import br.unitins.model.Edicao;
import br.unitins.model.Editora;
import br.unitins.model.Endereco;
import br.unitins.model.EnderecoEntrega;
import br.unitins.model.Pedido;
import br.unitins.model.Quadrinho;
import br.unitins.model.Quadrinista;
import br.unitins.model.Usuario;
import br.unitins.model.enums.FuncaoCredito;
import br.unitins.model.enums.GeneroQuadrinho;
import br.unitins.model.enums.StatusPedido;
import br.unitins.model.enums.TipoCapa;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuarkusTest
class MappersTest {

    @Inject
    QuadrinhoMapper quadrinhoMapper;

    @Inject
    QuadrinistaMapper quadrinistaMapper;

    @Inject
    EditoraMapper editoraMapper;

    @Inject
    ColecaoMapper colecaoMapper;

    @Inject
    EdicaoMapper edicaoMapper;

    @Inject
    CreditoMapper creditoMapper;

    @Inject
    UsuarioMapper usuarioMapper;

    @Inject
    EnderecoMapper enderecoMapper;

    @Inject
    PedidoMapper pedidoMapper;

    @Test
    void catalogoMappers_devemMapearTodasAsEntidadesEDtosDeResumo() {
        Editora editora = new Editora("Panini Comics", "11.222.333/0001-81");
        setId(editora, 1L);

        Quadrinho quadrinho = new Quadrinho("Watchmen", "Clássico absoluto", GeneroQuadrinho.ACAO);
        setId(quadrinho, 2L);

        Quadrinista quadrinista = new Quadrinista("Alan Moore", "Britânico", LocalDate.of(1953, 11, 18));
        setId(quadrinista, 3L);

        Colecao colecao = new Colecao(
                "DC Black Label", "Selo adulto",
                LocalDate.of(2018, 1, 1), LocalDate.of(2023, 12, 1), editora
        );
        setId(colecao, 4L);

        Edicao edicao = new Edicao(
                "Watchmen Definitiva", "Capa dura", new BigDecimal("149.90"), 25,
                1, LocalDate.of(2019, 3, 15), "978-0-306-40615-7", 5000,
                TipoCapa.CAPA_DURA, "18x27", editora, quadrinho, colecao
        );
        setId(edicao, 5L);
        colecao.addEdicao(edicao);

        Credito credito = new Credito(FuncaoCredito.ROTEIRISTA, quadrinho, quadrinista);
        setId(credito, 6L);

        EditoraResponseDTO editoraDTO = editoraMapper.toResponseDTO(editora);
        assertEquals(1L, editoraDTO.id());
        assertEquals("Panini Comics", editoraDTO.nome());
        assertEquals("11.222.333/0001-81", editoraDTO.cnpj());

        QuadrinhoResponseDTO quadrinhoDTO = quadrinhoMapper.toResponseDTO(quadrinho);
        QuadrinhoResumoDTO quadrinhoResumo = quadrinhoMapper.toResumoDTO(quadrinho);
        assertEquals("Watchmen", quadrinhoDTO.titulo());
        assertEquals("ACAO", quadrinhoDTO.genero());
        assertEquals(2L, quadrinhoResumo.id());
        assertEquals("Watchmen", quadrinhoResumo.titulo());

        QuadrinistaResponseDTO quadrinistaDTO = quadrinistaMapper.toResponseDTO(quadrinista);
        assertEquals("Alan Moore", quadrinistaDTO.nome());
        assertEquals("Britânico", quadrinistaDTO.nacionalidade());

        ColecaoResponseDTO colecaoDTO = colecaoMapper.toResponseDTO(colecao);
        ColecaoResumoDTO colecaoResumo = colecaoMapper.toResumoDTO(colecao);
        assertTrue(colecaoDTO.completa());
        assertEquals(1L, colecaoDTO.editora().id());
        assertEquals(1, colecaoDTO.edicoes().size());
        assertEquals("Watchmen Definitiva", colecaoDTO.edicoes().get(0).nome());
        assertEquals("DC Black Label", colecaoResumo.nome());

        EdicaoResponseDTO edicaoDTO = edicaoMapper.toResponseDTO(edicao);
        EdicaoResumoDTO edicaoResumo = edicaoMapper.toResumoDTO(edicao);
        assertEquals(5L, edicaoDTO.id());
        assertEquals(25, edicaoDTO.estoque());
        assertEquals(TipoCapa.CAPA_DURA, edicaoDTO.tipoCapa());
        assertEquals(4L, edicaoDTO.colecao().id());
        assertEquals(1L, edicaoDTO.editora().id());
        assertEquals(2L, edicaoDTO.quadrinho().id());
        assertEquals("Watchmen Definitiva", edicaoResumo.nome());

        CreditoResponseDTO creditoDTO = creditoMapper.toResponseDTO(credito);
        assertEquals(6L, creditoDTO.id());
        assertEquals(FuncaoCredito.ROTEIRISTA, creditoDTO.funcao());
        assertEquals(2L, creditoDTO.quadrinho().id());
        assertEquals(3L, creditoDTO.quadrinista().id());
    }

    @Test
    void usuarioEnderecoEPedidoMappers_devemMapearCorretamente() {
        UsuarioCreateDTO createDTO = new UsuarioCreateDTO(
                "João Silva", "joao@email.com", "529.982.247-25", "(63) 99999-0000", "SenhaForte123"
        );
        Usuario usuario = usuarioMapper.toEntity(createDTO, "kc-joao");
        setId(usuario, 10L);
        assertNull(usuarioMapper.toEntity(null, "kc-null"));

        UsuarioResponseDTO usuarioDTO = usuarioMapper.toResponseDTO(usuario);
        assertEquals(10L, usuarioDTO.id());
        assertEquals("joao@email.com", usuarioDTO.email());
        assertTrue(usuarioDTO.ativo());

        Endereco endereco = new Endereco(
                "Rua das Acácias", "120", "Apto 302", "Centro", "Palmas", "TO", "77020-488", true
        );
        usuario.addEndereco(endereco);
        setId(endereco, 20L);

        EnderecoResponseDTO enderecoDTO = enderecoMapper.toResponseDTO(endereco);
        assertEquals(20L, enderecoDTO.id());
        assertEquals(10L, enderecoDTO.usuarioId());
        assertTrue(enderecoDTO.principal());

        Editora editora = new Editora("Panini", "11.222.333/0001-81");
        Quadrinho quadrinho = new Quadrinho("Sandman", "Clássico", GeneroQuadrinho.FANTASIA);
        Edicao edicao = new Edicao(
                "Sandman #1", "Especial", new BigDecimal("45.00"), 10,
                1, null, "978-85-7351-600-5", 1000, TipoCapa.ESPECIAL, null, editora, quadrinho, null
        );
        setId(edicao, 30L);

        Pedido pedido = new Pedido(usuario, EnderecoEntrega.from(endereco));
        pedido.adicionarItem(edicao, 2);
        setId(pedido, 40L);

        PedidoResponseDTO pedidoDTO = pedidoMapper.toResponseDTO(pedido);
        assertEquals(40L, pedidoDTO.id());
        assertEquals(10L, pedidoDTO.usuarioId());
        assertEquals(StatusPedido.PENDENTE, pedidoDTO.statusPedido());
        assertEquals(new BigDecimal("90.00"), pedidoDTO.valorTotal());
        assertNotNull(pedidoDTO.enderecoEntrega());
        assertEquals("Rua das Acácias", pedidoDTO.enderecoEntrega().logradouro());
        assertEquals(1, pedidoDTO.itens().size());
        assertEquals(30L, pedidoDTO.itens().get(0).produtoId());
        assertEquals("Sandman #1", pedidoDTO.itens().get(0).produtoNome());
        assertEquals(new BigDecimal("90.00"), pedidoDTO.itens().get(0).subTotal());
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
