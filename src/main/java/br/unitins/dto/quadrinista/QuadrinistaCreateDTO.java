package br.unitins.dto.quadrinista;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record QuadrinistaCreateDTO(
        @NotBlank(message = "Nome é obrigatório.")
        @Size(max = 255, message = "Nome deve ter no máximo 255 caracteres.")
        String nome,

        @NotBlank(message = "Nacionalidade é obrigatória.")
        @Size(max = 50, message = "Nacionalidade deve ter no máximo 50 caracteres.")
        String nacionalidade,

        @NotNull(message = "Data de nascimento é obrigatória.")
        @PastOrPresent(message = "Data de nascimento não pode ser futura.")
        LocalDate dataNascimento) {
}
