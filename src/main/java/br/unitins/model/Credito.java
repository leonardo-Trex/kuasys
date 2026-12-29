package br.unitins.model;

import jakarta.persistence.*;

@Entity
@Table(name = "tb_credito")
public class Credito extends BaseEntity {

    @Column(nullable = false)
    private String funcao; // TODO: evoluir para um enum

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "quadrinho_id", nullable = false)
    private Quadrinho quadrinho;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "quadrinista_id", nullable = false)
    private Quadrinista quadrinista;

    public Credito() {
    }

    public String getFuncao() {
        return funcao;
    }

    public void setFuncao(String funcao) {
        this.funcao = funcao;
    }

    public Quadrinho getQuadrinho() {
        return quadrinho;
    }

    public void setQuadrinho(Quadrinho quadrinho) {
        this.quadrinho = quadrinho;
    }

    public Quadrinista getQuadrinista() {
        return quadrinista;
    }
}
