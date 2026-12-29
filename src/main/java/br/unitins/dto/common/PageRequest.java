package br.unitins.dto.common;

import br.unitins.exceptions.ValidationException;

import java.util.Locale;
import java.util.Map;

public record PageRequest(
        int page,
        int size,
        String sortField,
        String jpqlSortExpression,
        String direction
) {
    public static final int DEFAULT_PAGE = 0;
    public static final int DEFAULT_SIZE = 20;
    public static final int MAX_SIZE = 100;

    public static PageRequest of(
            int page,
            int size,
            String sort,
            String direction,
            Map<String, String> allowedSortFields,
            String defaultSortField
    ) {
        return of(page, size, sort, direction, allowedSortFields, defaultSortField, "asc");
    }

    public static PageRequest of(
            int page,
            int size,
            String sort,
            String direction,
            Map<String, String> allowedSortFields,
            String defaultSortField,
            String defaultDirection
    ) {
        if (page < 0) {
            throw new ValidationException("O número da página (page) deve ser maior ou igual a zero.");
        }
        if (size < 1 || size > MAX_SIZE) {
            throw new ValidationException("O tamanho da página (size) deve estar entre 1 e " + MAX_SIZE + ".");
        }

        String rawDirection = (direction == null || direction.isBlank()) ? defaultDirection : direction.trim();
        String normalizedDirection;
        if ("asc".equalsIgnoreCase(rawDirection)) {
            normalizedDirection = "ASC";
        } else if ("desc".equalsIgnoreCase(rawDirection)) {
            normalizedDirection = "DESC";
        } else {
            throw new ValidationException("Direção de ordenação inválida: '" + rawDirection + "'. Use 'asc' ou 'desc'.");
        }

        String resolvedSort = (sort == null || sort.isBlank()) ? defaultSortField : sort.trim();
        String jpqlExpression = allowedSortFields.get(resolvedSort);
        if (jpqlExpression == null) {
            throw new ValidationException(
                    "Campo de ordenação inválido: '" + resolvedSort + "'. Campos permitidos: "
                            + String.join(", ", allowedSortFields.keySet()) + "."
            );
        }

        return new PageRequest(page, size, resolvedSort, jpqlExpression, normalizedDirection);
    }

    public int offset() {
        return page * size;
    }

    public String orderByClause() {
        return " ORDER BY " + jpqlSortExpression + " " + direction.toUpperCase(Locale.ROOT);
    }
}
