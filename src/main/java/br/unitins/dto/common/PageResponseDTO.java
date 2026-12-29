package br.unitins.dto.common;

import java.util.List;

public record PageResponseDTO<T>(
        List<T> items,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
    public static <T> PageResponseDTO<T> of(List<T> items, int page, int size, long totalElements) {
        int totalPages = size <= 0 ? 0 : (int) Math.ceil((double) totalElements / size);
        return new PageResponseDTO<>(items, page, size, totalElements, totalPages);
    }

    public static <T> PageResponseDTO<T> empty(int page, int size) {
        return new PageResponseDTO<>(List.of(), page, size, 0L, 0);
    }
}
