package br.unitins.dto.carrinho;

import java.math.BigDecimal;
import java.util.List;

public record CarrinhoResponseDTO(
        List<CarrinhoItemResponseDTO> itens,
        Integer totalItens,
        BigDecimal valorTotal
) {
}
