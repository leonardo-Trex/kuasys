package br.unitins.model;

import br.unitins.converter.StatusPedidoConverter;
import br.unitins.model.enums.StatusPedido;
import jakarta.persistence.*;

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

    // TODO: verificar a necessidade disso depois
    @Column(name = "token_sessao")
    private String tokenSessao;

    //    TODO entender como lidar com esse caraq
    @Column(name = "data_pedido", nullable = false)
    private LocalDateTime dataPedido = LocalDateTime.now();

    @Column(name = "status_pedido", nullable = false, length = 50)
    @Convert(converter = StatusPedidoConverter.class)
    private StatusPedido statusPedido = StatusPedido.PENDENTE;

    @Column(name = "valor_total", precision = 19, scale = 2, nullable = false)
    private BigDecimal valorTotal;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<ItemPedido> itens = new ArrayList<>();

    public Pedido() {
    }

    public Pedido(Usuario u) {
        this.usuario = u;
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


}
