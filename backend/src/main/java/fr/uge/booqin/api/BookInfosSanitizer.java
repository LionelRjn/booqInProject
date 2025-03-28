package fr.uge.booqin.api;

import fr.uge.booqin.controller.book.BookInfos;
import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.book.Category;
import fr.uge.booqin.utils.ImageUtils;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
public class BookInfosSanitizer {
    private static final int MAX_IMAGE_SIZE = 1024 * 1024; // 1 MB
    private String title;
    private String author;
    private String publisher;
    private Integer publishedYear;
    private Integer pagesCount;
    private String isbn10;
    private String isbn13;
    private String description;
    private byte[] cover;
    private Set<String> categories;

    private BookInfosSanitizer() {

    }

    public static BookInfosSanitizer with() {
        return new BookInfosSanitizer();
    }

    public BookInfosSanitizer title(String title) {
        this.title = Objects.requireNonNull(title);
        return this;
    }

    public BookInfosSanitizer author(String author) {
        this.author = Objects.requireNonNullElse(author, "Unknown");
        return this;
    }

    public BookInfosSanitizer publisher(String publisher) {
        this.publisher = Objects.requireNonNullElse(publisher, "Unknown");
        return this;
    }

    public BookInfosSanitizer publishedYear(Integer publishedYear) {
        this.publishedYear = Objects.requireNonNullElse(publishedYear, 0);
        return this;
    }

    public BookInfosSanitizer pagesCount(Integer pagesCount) {
        this.pagesCount = Objects.requireNonNullElse(pagesCount, 0);
        return this;
    }

    public BookInfosSanitizer isbn10(String isbn10) {
        this.isbn10 = isbn10;
        return this;
    }

    public BookInfosSanitizer isbn13(String isbn13) {
        this.isbn13 = isbn13;
        return this;
    }

    public BookInfosSanitizer description(String description) {
        if (description != null) {
            this.description = description.substring(0, Math.min(description.length(), Book.MAX_DESCRIPTION_LENGTH));
        }
        return this;
    }

    public BookInfosSanitizer cover(byte[] cover) {
        if (cover == null) {
            return this;
        }
        if (cover.length > MAX_IMAGE_SIZE) {
            log.warn("huge image size: {}", cover.length);
            return this;
        }
        try {
            this.cover = ImageUtils.resizeImage(cover);
        } catch (IOException e) {
            log.warn("Could not resize cover", e);
        }
        return this;
    }

    public BookInfosSanitizer categories(Set<String> categories) {
        if (categories == null || categories.isEmpty()) {
            this.categories = Set.of("Unknown");
        } else {
            this.categories = categories.stream()
                    .filter(category -> category.length() >= Category.MIN_CATEGORY_NAME_LENGTH
                            && category.length() <= Category.MAX_CATEGORY_NAME_LENGTH)
                    .limit(Book.MAX_CATEGORY_NUMBER)
                    .collect(Collectors.toUnmodifiableSet());
        }
        return this;
    }

    public BookInfos sanitize() {
        return new BookInfos(title, author, publisher, publishedYear, pagesCount, isbn10, isbn13, description, cover, categories);
    }

    public static BookInfos sanitize(BookInfos bookInfos) {
        return BookInfosSanitizer.with()
                .title(bookInfos.title())
                .author(bookInfos.author())
                .publisher(bookInfos.publisher())
                .publishedYear(bookInfos.publishedYear())
                .pagesCount(bookInfos.pagesCount())
                .isbn10(bookInfos.isbn10())
                .isbn13(bookInfos.isbn13())
                .description(bookInfos.description())
                .cover(bookInfos.cover())
                .categories(bookInfos.categories())
                .sanitize();
    }
}