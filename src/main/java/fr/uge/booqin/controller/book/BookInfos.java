package fr.uge.booqin.controller.book;

import jakarta.validation.constraints.*;

import java.util.Set;

public record BookInfos(
        @NotBlank(message = "{bookInfos.name.notBlank}") String name,
        @NotBlank(message = "{bookInfos.author.notBlank}") String author,
        @NotBlank(message = "{bookInfos.publisher.notBlank") String publisher,
        @NotNull(message = "{bookInfos.publishedYear.notNull}") @Positive(message = "{publishedYear.positive}") Integer publishedYear,
        @NotNull(message = "{bookInfos.pagesCount.notNull}") @Positive(message = "{bookInfos.pagesCount.positive}") Integer pagesCount,
        @Pattern(regexp = "\\d{10}|\\d{13}|^$", message = "{isbn.pattern}") String isbn,
        String description,
        byte[] cover,
        @NotEmpty(message = "{bookInfos.categories.notEmpty}") Set<String> categories) {

}