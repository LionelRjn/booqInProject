package fr.uge.booqin.controller.book;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.Range;

import java.util.Objects;
import java.util.Set;

import static fr.uge.booqin.hibernate.entity.book.Author.MAX_AUTHOR_NAME_LENGTH;
import static fr.uge.booqin.hibernate.entity.book.Book.*;
import static fr.uge.booqin.hibernate.entity.book.Category.MAX_CATEGORY_NAME_LENGTH;
import static fr.uge.booqin.hibernate.entity.book.Category.MIN_CATEGORY_NAME_LENGTH;

/// A record representing the essential information of a book.
///
/// ## Fields
///
/// - `title` *(String, required)*: The title of the book. Must not be blank and must not exceed `MAX_TITLE_LENGTH` characters.
/// - `author` *(String, required)*: The name of the author. Must not be blank and must not exceed `MAX_AUTHOR_NAME_LENGTH` characters.
/// - `publisher` *(String, required)*: The name of the publisher. Must not be blank and must not exceed `MAX_PUBLISHER_LENGTH` characters.
/// - `publishedYear` *(Integer, required)*: The year the book was published. Must be between `1800` and `9999`.
/// - `pagesCount` *(Integer, required)*: The number of pages in the book. Must be between `1` and `10,000`.
/// - `isbn10` *(String, optional)*: The International Standard Book Number (ISBN). Must be a valid ISBN-10 format, or empty.
/// - `isbn13` *(String, optional)*: The International Standard Book Number (ISBN). Must be a valid ISBN-13 format, or empty.
/// - `description` *(String, optional)*: A short description of the book. Must not exceed `MAX_DESCRIPTION_LENGTH` characters.
/// - `cover` *(byte[], optional)*: The cover image of the book, stored as a byte array.
/// - `categories` *(Set<String>, required)*: A set of categories the book belongs to. Must not be empty, and each category name must be between `1` and `MAX_CATEGORY_NAME_LENGTH` characters.
///
/// ## Example of use
///
/// ```java
/// BookInfos book = new BookInfos(
///     "The Great Gatsby",
///     "F. Scott Fitzgerald",
///     "Scribner",
///     1925,
///     180,
///     "9780743273565",
///     "A novel set in the Roaring Twenties.",
///     null,
///     Set.of("Classic", "Fiction")
/// );
/// ```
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
        @Range(min = MIN_PUBLISHED_YEAR, max = MAX_PUBLISHED_YEAR, message = "{bookInfos.publishedYear.range}")
        Integer publishedYear,
        @NotNull(message = "{bookInfos.pagesCount.notNull}")
        @Range(min = MIN_PAGES_COUNT, max = MAX_PAGES_COUNT, message = "{bookInfos.pagesCount.range}")
        Integer pagesCount,
        @Pattern(regexp = ISBN10_PATTERN, message = "{isbn10.pattern}")
        String isbn10,
        @Pattern(regexp = ISBN13_PATTERN, message = "{isbn13.pattern}")
        String isbn13,
        @Size(max = MAX_DESCRIPTION_LENGTH, message = "{bookInfos.description.length}")
        String description,
        byte[] cover,
        @NotNull(message = "{bookInfos.categories.notNull}")
        @Size(min = MIN_CATEGORY_NUMBER, max = MAX_CATEGORY_NUMBER, message = "{bookInfos.categories.size}")
        @EachSize(min = MIN_CATEGORY_NAME_LENGTH, max = MAX_CATEGORY_NAME_LENGTH, message = "{bookInfos.categories.length}")
        Set<String> categories) {

    /// Creates a new instance of `BookInfos` with an updated cover image.
    ///
    /// @param cover The new cover image as a byte array, must not be null.
    /// @return A new `BookInfos` instance with the updated cover.
    /// @throws NullPointerException if `cover` is null.
    public BookInfos updateCover(byte[] cover) {
        Objects.requireNonNull(cover);
        return new BookInfos(
                title,
                author,
                publisher,
                publishedYear,
                pagesCount,
                isbn10,
                isbn13,
                description,
                cover,
                categories
        );
    }

}