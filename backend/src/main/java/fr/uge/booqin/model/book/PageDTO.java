package fr.uge.booqin.model.book;

import org.springframework.data.domain.Page;

import java.util.List;
import java.util.function.Function;

public record PageDTO<T>(
    List<T> content,
    int page,
    int size,
    int totalPages,
    long totalElements
) {
    public static <T, E> PageDTO<T> from(Page<E> page, Function<E, T> mapper) {
        return new PageDTO<>(
            page.getContent().stream().map(mapper).toList(),
            page.getNumber(),
            page.getSize(),
            page.getTotalPages(),
            page.getTotalElements()
        );
    }
}