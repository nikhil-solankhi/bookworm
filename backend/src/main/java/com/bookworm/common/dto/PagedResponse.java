package com.bookworm.common.dto;

import org.springframework.data.domain.Page;

import java.util.List;
import java.util.function.Function;

public record PagedResponse<T>(
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean last,
        List<T> content
) {
    public static <E, T> PagedResponse<T> from(Page<E> pageData, Function<E, T> mapper) {
        return new PagedResponse<>(
                pageData.getNumber(),
                pageData.getSize(),
                pageData.getTotalElements(),
                pageData.getTotalPages(),
                pageData.isLast(),
                pageData.getContent().stream().map(mapper).toList()
        );
    }
}
