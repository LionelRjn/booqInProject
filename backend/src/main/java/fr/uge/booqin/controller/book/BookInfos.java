package fr.uge.booqin.controller.book;

import jakarta.validation.constraints.*;

import java.util.Objects;
import java.util.Set;

public record BookInfos(
        @NotBlank(message = "{bookInfos.name.notBlank}")
        @Size(max = 100, message = "{bookInfos.name.length}")
        String name,
        @NotBlank(message = "{bookInfos.author.notBlank}")
        @Size(max = 100, message = "{bookInfos.author.length}")
        String author,
        @NotBlank(message = "{bookInfos.publisher.notBlank}")
        @Size(max = 100, message = "{bookInfos.publisher.length}")
        String publisher,
        @NotNull(message = "{bookInfos.publishedYear.notNull}")
        @Positive(message = "{publishedYear.positive}")
        Integer publishedYear,
        @NotNull(message = "{bookInfos.pagesCount.notNull}")
        @Positive(message = "{bookInfos.pagesCount.positive}")
        Integer pagesCount,
        @Pattern(regexp = "\\d{10}|\\d{13}|^$", message = "{isbn.pattern}")
        String isbn,
        @Size(max = 800, message = "{bookInfos.description.length}")
        String description,
        byte[] cover,
        @NotEmpty(message = "{bookInfos.categories.notEmpty}")
        @EachSize(min = 1, max = 100, message = "{bookInfos.categories.length}")
        Set<String> categories) {

    public BookInfos {
        /*name = name.trim();
        author = author.trim();
        publisher = publisher.trim();*/
    }

    public BookInfos(BookInfos other, byte[] cover) {
        this(
                other.name,
                other.author,
                other.publisher,
                other.publishedYear,
                other.pagesCount,
                other.isbn,
                other.description,
                Objects.requireNonNull(cover),
                other.categories
        );
    }

}