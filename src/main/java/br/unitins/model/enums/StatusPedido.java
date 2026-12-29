package br.unitins.model.enums;

import br.unitins.exceptions.ValidationException;

public enum StatusPedido {
    PENDENTE(1L, "Pendente"),
    AGUARDANDO_PAGAMENTO(2L, "Aguardando Pagamento"),
    PAGO(3L, "Pago"),
    ENVIADO(4L, "Enviado"),
    ENTREGUE(5L, "Entregue"),
    CANCELADO(6L, "Cancelado");

    private final Long id;
    private final String nome;

    private StatusPedido(Long id, String nome) {
        this.id = id;
        this.nome = nome;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public static StatusPedido valueOf(Long id) {
        if (id == null) {
            return null;
        }

        for (StatusPedido status : values()) {
            if (status.getId().equals(id)) {
                return status;
            }
        }
        throw new ValidationException("Código inválido para status de pedido: " + id);
    }
}
