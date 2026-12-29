package br.unitins.model;

import br.unitins.exceptions.ConflictException;
import br.unitins.exceptions.ValidationException;
import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo_produto", discriminatorType = DiscriminatorType.STRING)
@Table(name = "tb_produto")
public abstract class Produto extends BaseEntity {

    @Column(nullable = false)
    private String nome;

    @Column(length = 1000, nullable = false)
    private String descricao;

    @Column(precision = 10, scale = 2, nullable = false)
    private BigDecimal preco;

    @Column(nullable = false)
    private Integer estoque;

    public Produto() {
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public void setPreco(BigDecimal preco) {
        this.preco = preco;
    }

    public Integer getEstoque() {
        return estoque;
    }

    public void setEstoque(Integer estoque) {
        this.estoque = estoque;
    }

    public void baixarEstoque(int quantidade) {
        if (quantidade <= 0) {
            throw new ValidationException("A quantidade para baixa de estoque deve ser maior que zero.");
        }
        int disponivel = this.estoque == null ? 0 : this.estoque;
        if (disponivel < quantidade) {
            throw new ConflictException("Estoque insuficiente para o produto '" + this.nome + "'. Disponível: " + disponivel + ".");
        }
        this.estoque = disponivel - quantidade;
    }

    public void estornarEstoque(int quantidade) {
        if (quantidade <= 0) {
            throw new ValidationException("A quantidade para estorno de estoque deve ser maior que zero.");
        }
        int atual = this.estoque == null ? 0 : this.estoque;
        this.estoque = atual + quantidade;
    }
}
