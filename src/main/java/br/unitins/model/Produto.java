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

    protected Produto() {
    }

    protected Produto(String nome, String descricao, BigDecimal preco, Integer estoque) {
        alterarDadosBasicos(nome, descricao);
        alterarPreco(preco);
        ajustarEstoque(estoque);
    }

    public String getNome() {
        return nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public Integer getEstoque() {
        return estoque;
    }

    public void alterarDadosBasicos(String nome, String descricao) {
        if (nome == null || nome.isBlank()) {
            throw new ValidationException("O nome do produto é obrigatório.");
        }
        if (descricao == null || descricao.isBlank()) {
            throw new ValidationException("A descrição do produto é obrigatória.");
        }
        this.nome = nome;
        this.descricao = descricao;
    }

    public void alterarPreco(BigDecimal novoPreco) {
        if (novoPreco == null || novoPreco.signum() <= 0) {
            throw new ValidationException("O preço do produto deve ser maior que zero.");
        }
        this.preco = novoPreco;
    }

    public void ajustarEstoque(Integer novoEstoque) {
        if (novoEstoque == null || novoEstoque < 0) {
            throw new ValidationException("O estoque do produto não pode ser negativo.");
        }
        this.estoque = novoEstoque;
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
