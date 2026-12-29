package br.unitins.model;

import br.unitins.exceptions.ValidationException;
import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "tb_item_pedido")
public class ItemPedido extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "produto_id", nullable = false)
    private Produto produto;

    @Column(nullable = false)
    private Integer quantidade;

    @Column(name = "preco_unitario", precision = 19, scale = 2, nullable = false)
    private BigDecimal precoUnitario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pedido_id", nullable = false)
    private Pedido pedido;

    protected ItemPedido() {
    }

    public ItemPedido(Produto produto, Integer quantidade, BigDecimal precoUnitario) {
        if (produto == null) {
            throw new ValidationException("O produto do item do pedido é obrigatório.");
        }
        if (quantidade == null || quantidade <= 0) {
            throw new ValidationException("A quantidade do item deve ser maior que zero.");
        }
        if (precoUnitario == null || precoUnitario.signum() <= 0) {
            throw new ValidationException("O preço unitário do item deve ser maior que zero.");
        }
        this.produto = produto;
        this.quantidade = quantidade;
        this.precoUnitario = precoUnitario;
    }

    public Produto getProduto() {
        return produto;
    }

    public Integer getQuantidade() {
        return quantidade;
    }

    public BigDecimal getPrecoUnitario() {
        return precoUnitario;
    }

    public Pedido getPedido() {
        return pedido;
    }

    void atribuirPedido(Pedido pedido) {
        this.pedido = pedido;
    }

    public BigDecimal calcularSubTotal() {
        if (precoUnitario == null || quantidade == null) {
            return BigDecimal.ZERO;
        }
        return precoUnitario.multiply(BigDecimal.valueOf(quantidade));
    }

}
