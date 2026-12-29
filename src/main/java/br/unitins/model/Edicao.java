package br.unitins.model;

import br.unitins.converter.TipoCapaConverter;
import br.unitins.model.enums.TipoCapa;
import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@DiscriminatorValue("EDICAO")
public class Edicao extends Produto {
// TODO add Genero support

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

    @JoinColumn(name = "editora_id")
    @ManyToOne(fetch = FetchType.LAZY)
    private Editora editora;

    @JoinColumn(name = "quadrinho_id")
    @ManyToOne(fetch = FetchType.LAZY)
    private Quadrinho quadrinho;

    public Edicao() {
    }

    public Integer getNumero() {
        return numero;
    }

    public void setNumero(Integer numero) {
        this.numero = numero;
    }

    public LocalDate getDataPublicacao() {
        return dataPublicacao;
    }

    public void setDataPublicacao(LocalDate dataPublicacao) {
        this.dataPublicacao = dataPublicacao;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public Integer getTiragem() {
        return tiragem;
    }

    public void setTiragem(Integer tiragem) {
        this.tiragem = tiragem;
    }

    public TipoCapa getTipoCapa() {
        return tipoCapa;
    }

    public void setTipoCapa(TipoCapa tipoCapa) {
        this.tipoCapa = tipoCapa;
    }

    public String getDimensoes() {
        return dimensoes;
    }

    public void setDimensoes(String dimensoes) {
        this.dimensoes = dimensoes;
    }

    public Colecao getColecao() {
        return colecao;
    }

    public void setColecao(Colecao colecao) {
        this.colecao = colecao;
    }

    public Editora getEditora() {
        return editora;
    }

    public void setEditora(Editora editora) {
        this.editora = editora;
    }

    public Quadrinho getQuadrinho() {
        return quadrinho;
    }

    public void setQuadrinho(Quadrinho quadrinho) {
        this.quadrinho = quadrinho;
    }
}
