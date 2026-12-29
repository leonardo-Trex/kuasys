package br.unitins.dto.carrinho;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CarrinhoCheckoutDTO(
        @NotNull(message = "ID do endereço de entrega é obrigatório.")
        @Positive(message = "ID do endereço de entrega deve ser positivo.")
        Long enderecoId
) {
}
