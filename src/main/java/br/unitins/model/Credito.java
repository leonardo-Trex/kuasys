package br.unitins.model;

import br.unitins.converter.FuncaoCreditoConverter;
import br.unitins.exceptions.ValidationException;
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

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "quadrinho_id", nullable = false)
    private Quadrinho quadrinho;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "quadrinista_id", nullable = false)
    private Quadrinista quadrinista;

    protected Credito() {
    }

    public Credito(FuncaoCredito funcao, Quadrinho quadrinho, Quadrinista quadrinista) {
        atualizar(funcao, quadrinho, quadrinista);
    }

    public void atualizar(FuncaoCredito funcao, Quadrinho quadrinho, Quadrinista quadrinista) {
        if (funcao == null) {
            throw new ValidationException("A função do crédito é obrigatória.");
        }
        if (quadrinho == null) {
            throw new ValidationException("O quadrinho do crédito é obrigatório.");
        }
        if (quadrinista == null) {
            throw new ValidationException("O quadrinista do crédito é obrigatório.");
        }
        this.funcao = funcao;
        this.quadrinho = quadrinho;
        this.quadrinista = quadrinista;
    }

    public FuncaoCredito getFuncao() {
        return funcao;
    }

    public Quadrinho getQuadrinho() {
        return quadrinho;
    }

    public Quadrinista getQuadrinista() {
        return quadrinista;
    }

    void atribuirQuadrinho(Quadrinho quadrinho) {
        this.quadrinho = quadrinho;
    }
}
