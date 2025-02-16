package fr.uge.booqin.controller.book;

import jakarta.validation.constraints.*;

import java.util.Objects;
import java.util.Set;

import static fr.uge.booqin.hibernate.entity.book.Book.*;

public record BookInfos(
        @NotBlank(message = "{bookInfos.name.notBlank}")
        @Size(max = MAX_TITLE_LENGTH, message = "{bookInfos.name.length}")
        String title,
        @NotBlank(message = "{bookInfos.author.notBlank}")
        @Size(max = MAX_AUTHOR_NAME_LENGTH, message = "{bookInfos.author.length}")
        String author,
        @NotBlank(message = "{bookInfos.publisher.notBlank}")
        @Size(max = MAX_PUBLISHER_LENGTH, message = "{bookInfos.publisher.length}")
        String publisher,
        @NotNull(message = "{bookInfos.publishedYear.notNull}")
        @Positive(message = "{publishedYear.positive}")
        Integer publishedYear,
        @NotNull(message = "{bookInfos.pagesCount.notNull}")
        @Positive(message = "{bookInfos.pagesCount.positive}")
        Integer pagesCount,
        @Pattern(regexp = "\\d{10}|\\d{13}|^$", message = "{isbn.pattern}")
        String isbn,
        @Size(max = MAX_DESCRIPTION_LENGTH, message = "{bookInfos.description.length}")
        String description,
        byte[] cover,
        @NotEmpty(message = "{bookInfos.categories.notEmpty}")
        @EachSize(min = 1, max = MAX_CATEGORY_NAME_LENGTH, message = "{bookInfos.categories.length}")
        Set<String> categories) {

    public BookInfos(BookInfos other, byte[] cover) {
        this(
                other.title,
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