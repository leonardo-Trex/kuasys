package br.unitins.dto.carrinho;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CarrinhoItemUpdateDTO(
        @NotNull(message = "Quantidade é obrigatória.")
        @Positive(message = "Quantidade deve ser maior que zero.")
        Integer quantidade
) {
}
