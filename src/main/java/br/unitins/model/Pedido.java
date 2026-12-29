package br.unitins.model;

import br.unitins.converter.StatusPedidoConverter;
import br.unitins.exceptions.ValidationException;
import br.unitins.model.enums.StatusPedido;
import jakarta.persistence.*;
import jakarta.ws.rs.ForbiddenException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
@Table(name = "tb_pedido")
public class Pedido extends BaseEntity {

    @ManyToOne
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    // TODO: remover na Fase 2B com a introdução do carrinho autenticado no Redis
    @Column(name = "token_sessao")
    private String tokenSessao;

    @Column(name = "data_pedido", nullable = false)
    private LocalDateTime dataPedido = LocalDateTime.now();

    @Column(name = "status_pedido", nullable = false)
    @Convert(converter = StatusPedidoConverter.class)
    private StatusPedido statusPedido = StatusPedido.PENDENTE;

    @Column(name = "valor_total", precision = 19, scale = 2, nullable = false)
    private BigDecimal valorTotal;

    @Embedded
    private EnderecoEntrega enderecoEntrega;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<ItemPedido> itens = new ArrayList<>();

    public Pedido() {
    }

    public Pedido(Usuario u) {
        this.usuario = u;
    }

    public Pedido(Usuario u, EnderecoEntrega enderecoEntrega) {
        this.usuario = u;
        this.enderecoEntrega = enderecoEntrega;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public String getTokenSessao() {
        return tokenSessao;
    }

    public LocalDateTime getDataPedido() {
        return dataPedido;
    }

    public StatusPedido getStatusPedido() {
        return statusPedido;
    }

    public void setStatusPedido(StatusPedido statusPedido) {
        this.statusPedido = statusPedido;
    }

    public BigDecimal getValorTotal() {
        return valorTotal;
    }

    public void setValorTotal(BigDecimal valorTotal) {
        this.valorTotal = valorTotal;
    }

    public EnderecoEntrega getEnderecoEntrega() {
        return enderecoEntrega;
    }

    public void addItem(ItemPedido item) {
        if (item != null) {
            item.setPedido(this);
            this.itens.add(item);
        }
    }

    public void removeItem(ItemPedido item) {
        if (item != null) {
            this.itens.remove(item);
            item.setPedido(null);
        }
    }

    public List<ItemPedido> getItens() {
        return Collections.unmodifiableList(this.itens);
    }

    public void calcularTotal() {
        BigDecimal soma = BigDecimal.ZERO;

        for (ItemPedido ip : this.itens) {
            soma = soma.add(ip.calcularSubTotal());
        }

        this.valorTotal = soma;
    }

    public boolean isTerminal() {
        return this.statusPedido == StatusPedido.ENTREGUE || this.statusPedido == StatusPedido.CANCELADO;
    }

    public void avancarStatus(StatusPedido novoStatus) {
        if (novoStatus == null) {
            throw new ValidationException("O novo status do pedido é obrigatório.");
        }
        if (isTerminal()) {
            throw new ValidationException("Não é possível alterar um pedido no status terminal " + this.statusPedido + ".");
        }

        boolean transicaoValida = switch (this.statusPedido) {
            case PENDENTE -> novoStatus == StatusPedido.AGUARDANDO_PAGAMENTO;
            case AGUARDANDO_PAGAMENTO -> novoStatus == StatusPedido.PAGO;
            case PAGO -> novoStatus == StatusPedido.ENVIADO;
            case ENVIADO -> novoStatus == StatusPedido.ENTREGUE;
            default -> false;
        };

        if (!transicaoValida) {
            throw new ValidationException(
                    "Transição de status inválida de " + this.statusPedido + " para " + novoStatus + "."
            );
        }
        this.statusPedido = novoStatus;
    }

    public void cancelar(boolean isAdmin) {
        if (this.statusPedido == StatusPedido.CANCELADO) {
            throw new ValidationException("O pedido já está cancelado.");
        }
        if (this.statusPedido == StatusPedido.ENTREGUE) {
            throw new ValidationException("Não é possível cancelar um pedido já entregue.");
        }
        if (!isAdmin
                && this.statusPedido != StatusPedido.PENDENTE
                && this.statusPedido != StatusPedido.AGUARDANDO_PAGAMENTO) {
            throw new ForbiddenException(
                    "Clientes só podem cancelar pedidos em status PENDENTE ou AGUARDANDO_PAGAMENTO."
            );
        }

        for (ItemPedido item : this.itens) {
            if (item.getProduto() != null && item.getQuantidade() != null) {
                item.getProduto().estornarEstoque(item.getQuantidade());
            }
        }
        this.statusPedido = StatusPedido.CANCELADO;
    }

}
