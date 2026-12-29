package br.unitins.dto.edicao;

import br.unitins.validation.Isbn;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record EdicaoCreateDTO(
        @NotBlank(message = "Nome da edição é obrigatório.")
        @Size(max = 255, message = "Nome da edição deve ter no máximo 255 caracteres.")
        String nome,

        @NotBlank(message = "Descrição é obrigatória.")
        @Size(max = 1000, message = "Descrição deve ter no máximo 1000 caracteres.")
        String descricao,

        @NotNull(message = "Preço é obrigatório.")
        @Positive(message = "Preço deve ser maior que zero.")
        BigDecimal preco,

        @NotNull(message = "Número da edição é obrigatório.")
        @Positive(message = "Número da edição deve ser positivo.")
        Integer numero,

        LocalDate dataPublicacao,

        @NotBlank(message = "ISBN é obrigatório.")
        @Size(max = 20, message = "ISBN deve ter no máximo 20 caracteres.")
        @Isbn
        String isbn,

        @Positive(message = "Tiragem deve ser positiva.")
        Integer tiragem,

        @NotNull(message = "Tipo de capa é obrigatório.")
        @Positive(message = "ID do tipo de capa deve ser positivo.")
        Long tipoCapaId,

        @Size(max = 50, message = "Dimensões deve ter no máximo 50 caracteres.")
        String dimensoes,

        @Positive(message = "ID da coleção deve ser positivo.")
        Long colecaoId,

        @NotNull(message = "Editora é obrigatória.")
        @Positive(message = "ID da editora deve ser positivo.")
        Long editoraId,

        @NotNull(message = "Quadrinho é obrigatório.")
        @Positive(message = "ID do quadrinho deve ser positivo.")
        Long quadrinhoId,

        @NotNull(message = "Estoque é obrigatório.")
        @PositiveOrZero(message = "Estoque não pode ser negativo.")
        Integer estoque
) {
}
