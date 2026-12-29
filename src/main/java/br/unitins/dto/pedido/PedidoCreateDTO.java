package br.unitins.dto.pedido;

import br.unitins.dto.itempedido.ItemPedidoCreateDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record PedidoCreateDTO(
        @NotEmpty(message = "O pedido deve conter ao menos um item.")
        List<@Valid @NotNull(message = "Item do pedido não pode ser nulo.") ItemPedidoCreateDTO> itens
) {
}
