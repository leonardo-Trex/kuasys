package br.unitins.dto.pedido;

import br.unitins.model.enums.StatusPedido;
import jakarta.validation.constraints.NotNull;

public record PedidoStatusUpdateDTO(
        @NotNull(message = "O status do pedido é obrigatório.")
        StatusPedido status
) {
}
