package br.unitins.dto.itempedido;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ItemPedidoCreateDTO(
        @NotNull(message = "ID da edição é obrigatório.")
        @Positive(message = "ID da edição deve ser positivo.")
        Long edicaoId,

        @NotNull(message = "Quantidade é obrigatória.")
        @Positive(message = "Quantidade deve ser maior que zero.")
        Integer quantidade
) {
}
