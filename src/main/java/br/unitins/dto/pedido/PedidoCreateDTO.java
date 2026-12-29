package br.unitins.dto.pedido;

import br.unitins.dto.itempedido.ItemPedidoCreateDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

public record PedidoCreateDTO(
        @NotNull(message = "ID do endereço de entrega é obrigatório.")
        @Positive(message = "ID do endereço de entrega deve ser positivo.")
        Long enderecoId,

        @NotEmpty(message = "O pedido deve conter ao menos um item.")
        List<@Valid @NotNull(message = "Item do pedido não pode ser nulo.") ItemPedidoCreateDTO> itens
) {
}
