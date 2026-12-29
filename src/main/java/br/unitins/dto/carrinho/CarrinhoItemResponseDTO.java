package br.unitins.dto.carrinho;

import java.math.BigDecimal;

public record CarrinhoItemResponseDTO(
        Long edicaoId,
        String nomeEdicao,
        BigDecimal precoUnitario,
        Integer quantidade,
        Integer estoqueDisponivel,
        BigDecimal subTotal
) {
}
