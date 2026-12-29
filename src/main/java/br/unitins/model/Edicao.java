package br.unitins.model;

import br.unitins.converter.TipoCapaConverter;
import br.unitins.exceptions.ValidationException;
import br.unitins.model.enums.TipoCapa;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

@Entity
@DiscriminatorValue("EDICAO")
public class Edicao extends Produto {

    @Column(nullable = false)
    private Integer numero;

    @Column(name = "data_publicacao")
    private LocalDate dataPublicacao;

    @Column(nullable = false, unique = true, length = 20)
    private String isbn;

    private Integer tiragem;

    @Column(name = "codigo_tipo_capa", nullable = false)
    @Convert(converter = TipoCapaConverter.class)
    private TipoCapa tipoCapa;

    @Column(length = 50)
    private String dimensoes;

    @JoinColumn(name = "colecao_id")
    @ManyToOne(fetch = FetchType.LAZY)
    private Colecao colecao;

    @JoinColumn(name = "editora_id", nullable = false)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Editora editora;

    @JoinColumn(name = "quadrinho_id", nullable = false)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Quadrinho quadrinho;

    protected Edicao() {
    }

    public Edicao(
            String nome,
            String descricao,
            BigDecimal preco,
            Integer estoque,
            Integer numero,
            LocalDate dataPublicacao,
            String isbn,
            Integer tiragem,
            TipoCapa tipoCapa,
            String dimensoes,
            Editora editora,
            Quadrinho quadrinho,
            Colecao colecao
    ) {
        super(nome, descricao, preco, estoque);
        aplicarDadosEdicao(numero, dataPublicacao, isbn, tiragem, tipoCapa, dimensoes, editora, quadrinho, colecao);
    }

    public void atualizar(
            String nome,
            String descricao,
            BigDecimal preco,
            Integer estoque,
            Integer numero,
            LocalDate dataPublicacao,
            String isbn,
            Integer tiragem,
            TipoCapa tipoCapa,
            String dimensoes,
            Editora editora,
            Quadrinho quadrinho,
            Colecao colecao
    ) {
        validarDadosEdicao(numero, isbn, tiragem, tipoCapa, editora, quadrinho, colecao);
        alterarDadosBasicos(nome, descricao);
        alterarPreco(preco);
        ajustarEstoque(estoque);
        aplicarDadosEdicao(numero, dataPublicacao, isbn, tiragem, tipoCapa, dimensoes, editora, quadrinho, colecao);
    }

    public void vincularColecao(Colecao colecao) {
        validarConsistenciaEditoraColecao(this.editora, colecao);
        this.colecao = colecao;
    }

    private void aplicarDadosEdicao(
            Integer numero,
            LocalDate dataPublicacao,
            String isbn,
            Integer tiragem,
            TipoCapa tipoCapa,
            String dimensoes,
            Editora editora,
            Quadrinho quadrinho,
            Colecao colecao
    ) {
        validarDadosEdicao(numero, isbn, tiragem, tipoCapa, editora, quadrinho, colecao);
        this.numero = numero;
        this.dataPublicacao = dataPublicacao;
        this.isbn = isbn;
        this.tiragem = tiragem;
        this.tipoCapa = tipoCapa;
        this.dimensoes = dimensoes;
        this.editora = editora;
        this.quadrinho = quadrinho;
        this.colecao = colecao;
    }

    private static void validarDadosEdicao(
            Integer numero,
            String isbn,
            Integer tiragem,
            TipoCapa tipoCapa,
            Editora editora,
            Quadrinho quadrinho,
            Colecao colecao
    ) {
        if (numero == null || numero <= 0) {
            throw new ValidationException("O número da edição deve ser maior que zero.");
        }
        if (isbn == null || isbn.isBlank()) {
            throw new ValidationException("O ISBN da edição é obrigatório.");
        }
        if (tiragem != null && tiragem <= 0) {
            throw new ValidationException("A tiragem da edição deve ser maior que zero.");
        }
        if (tipoCapa == null) {
            throw new ValidationException("O tipo de capa da edição é obrigatório.");
        }
        if (editora == null) {
            throw new ValidationException("A editora da edição é obrigatória.");
        }
        if (quadrinho == null) {
            throw new ValidationException("O quadrinho da edição é obrigatório.");
        }
        validarConsistenciaEditoraColecao(editora, colecao);
    }

    private static void validarConsistenciaEditoraColecao(Editora editora, Colecao colecao) {
        if (colecao == null) {
            return;
        }
        Editora editoraDaColecao = colecao.getEditora();
        if (editoraDaColecao == null || editora == null) {
            throw new ValidationException("A editora da edição deve ser a mesma editora da coleção informada.");
        }
        boolean mesmaInstancia = editoraDaColecao == editora;
        boolean mesmoId = editoraDaColecao.getId() != null && Objects.equals(editoraDaColecao.getId(), editora.getId());
        if (!mesmaInstancia && !mesmoId) {
            throw new ValidationException("A editora da edição deve ser a mesma editora da coleção informada.");
        }
    }

    public Integer getNumero() {
        return numero;
    }

    public LocalDate getDataPublicacao() {
        return dataPublicacao;
    }

    public String getIsbn() {
        return isbn;
    }

    public Integer getTiragem() {
        return tiragem;
    }

    public TipoCapa getTipoCapa() {
        return tipoCapa;
    }

    public String getDimensoes() {
        return dimensoes;
    }

    public Colecao getColecao() {
        return colecao;
    }

    public Editora getEditora() {
        return editora;
    }

    public Quadrinho getQuadrinho() {
        return quadrinho;
    }

    void atribuirColecao(Colecao colecao) {
        if (colecao != null) {
            validarConsistenciaEditoraColecao(this.editora, colecao);
        }
        this.colecao = colecao;
    }

    void atribuirQuadrinho(Quadrinho quadrinho) {
        this.quadrinho = quadrinho;
    }
}
