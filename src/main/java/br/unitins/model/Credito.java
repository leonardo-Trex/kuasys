package br.unitins.model;

import br.unitins.converter.FuncaoCreditoConverter;
import br.unitins.model.enums.FuncaoCredito;
import jakarta.persistence.*;

@Entity
@Table(
        name = "tb_credito",
        uniqueConstraints = @UniqueConstraint(columnNames = {"quadrinho_id", "quadrinista_id", "codigo_funcao"})
)
public class Credito extends BaseEntity {

    @Column(name = "codigo_funcao", nullable = false)
    @Convert(converter = FuncaoCreditoConverter.class)
    private FuncaoCredito funcao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "quadrinho_id", nullable = false)
    private Quadrinho quadrinho;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "quadrinista_id", nullable = false)
    private Quadrinista quadrinista;

    public Credito() {
    }

    public FuncaoCredito getFuncao() {
        return funcao;
    }

    public void setFuncao(FuncaoCredito funcao) {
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

    public void setQuadrinista(Quadrinista quadrinista) {
        this.quadrinista = quadrinista;
    }
}
