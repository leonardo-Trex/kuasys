package br.unitins.dto.quadrinho;

import br.unitins.model.enums.GeneroQuadrinho;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record QuadrinhoCreateDTO(
        @NotBlank(message = "Título é obrigatório.")
        @Size(max = 255, message = "Título deve ter no máximo 255 caracteres.")
        String titulo,

        @Size(max = 1000, message = "Sinopse deve ter no máximo 1000 caracteres.")
        String sinopse,

        @NotNull(message = "Gênero é obrigatório.")
        GeneroQuadrinho genero) {
}
