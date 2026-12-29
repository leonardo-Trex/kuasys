package br.unitins.dto.credito;

import br.unitins.model.enums.FuncaoCredito;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreditoCreateDTO(
        @NotNull(message = "Função é obrigatória.")
        FuncaoCredito funcao,

        @NotNull(message = "ID do quadrinho é obrigatório.")
        @Positive(message = "ID do quadrinho deve ser positivo.")
        Long quadrinhoId,

        @NotNull(message = "ID do quadrinista é obrigatório.")
        @Positive(message = "ID do quadrinista deve ser positivo.")
        Long quadrinistaId
) {
}
