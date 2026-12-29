package br.unitins.dto.colecao;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record ColecaoCreateDTO(
        @NotBlank(message = "Nome é obrigatório.")
        @Size(max = 255, message = "Nome deve ter no máximo 255 caracteres.")
        String nome,

        @NotBlank(message = "Descrição é obrigatória.")
        String descricao,

        @NotNull(message = "Editora é obrigatória.")
        @Positive(message = "ID da editora deve ser positivo.")
        Long editoraId,

        @NotNull(message = "Data de início de publicação é obrigatória.")
        LocalDate dataInicioPublicacao,

        LocalDate dataFimPublicacao) {
}
