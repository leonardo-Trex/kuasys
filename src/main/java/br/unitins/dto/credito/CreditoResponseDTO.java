package br.unitins.dto.credito;

import br.unitins.dto.quadrinho.QuadrinhoResumoDTO;
import br.unitins.dto.quadrinista.QuadrinistaResponseDTO;
import br.unitins.model.enums.FuncaoCredito;

public record CreditoResponseDTO(
        Long id,
        FuncaoCredito funcao,
        QuadrinhoResumoDTO quadrinho,
        QuadrinistaResponseDTO quadrinista
) {
}
