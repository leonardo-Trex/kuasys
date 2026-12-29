package br.unitins.dto.endereco;

import br.unitins.validation.Cep;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record EnderecoCreateDTO(
        @NotBlank(message = "Logradouro é obrigatório.")
        @Size(max = 150, message = "Logradouro deve ter no máximo 150 caracteres.")
        String logradouro,

        @NotBlank(message = "Número é obrigatório.")
        @Size(max = 20, message = "Número deve ter no máximo 20 caracteres.")
        String numero,

        @Size(max = 100, message = "Complemento deve ter no máximo 100 caracteres.")
        String complemento,

        @NotBlank(message = "Bairro é obrigatório.")
        @Size(max = 80, message = "Bairro deve ter no máximo 80 caracteres.")
        String bairro,

        @NotBlank(message = "Cidade é obrigatória.")
        @Size(max = 80, message = "Cidade deve ter no máximo 80 caracteres.")
        String cidade,

        @NotBlank(message = "Estado (UF) é obrigatório.")
        @Pattern(regexp = "^[A-Z]{2}$", message = "Estado deve ser uma sigla UF válida em maiúsculas (ex: TO, SP).")
        String estado,

        @NotBlank(message = "CEP é obrigatório.")
        @Cep
        String cep
) {

}
