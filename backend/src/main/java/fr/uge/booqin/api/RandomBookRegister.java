package fr.uge.booqin.api;

import fr.uge.booqin.controller.book.BookInfos;
import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.book.Category;
import fr.uge.booqin.service.book.BookService;
import fr.uge.booqin.utils.ImageUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.*;
import java.util.stream.Collectors;

public class RandomBookRegister {
    private static final Logger LOGGER = LoggerFactory.getLogger(RandomBookRegister.class);
    private static final int MAX_AUTHORS_TO_PROCESS = 3;

    private final List<String> authors;
    private final BookService bookService;
    private final BookApiService bookApiService;
    private final Random random = new Random();

    private RandomBookRegister(List<String> authors, BookService bookService, BookApiService bookApiService) {
        this.authors = Objects.requireNonNull(authors);
        this.bookService = Objects.requireNonNull(bookService);
        this.bookApiService = Objects.requireNonNull(bookApiService);
    }

    private Set<String> getAuthorsToProcess() {
        var set = new HashSet<String>();
        while (set.size() < MAX_AUTHORS_TO_PROCESS) {
            var author = authors.get(random.nextInt(authors.size()));
            set.add(author);
        }
        return set;
    }

    private BookInfos sanitizeBookInfos(String author, BookInfos bookInfos) {
        return BookInfosSanitizer.with()
                .title(bookInfos.title())
                .author(author)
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

    public void enrichDatabaseWithBooks() {
        LOGGER.info("Registering books...");
        var authors = getAuthorsToProcess();
        for (var author : authors) {
            LOGGER.info("Author: {}", author);
            var page = 0;
            var registered = 0;
            while (registered == 0) {
                page++;
                LOGGER.info("Page: {}", page);
                var books = bookApiService.searchBooksByAuthor(author, page);
                if (books.isEmpty()) {
                    LOGGER.warn("No books found for author {}", author);
                    break;
                }
                var bookBatch = books.stream().map(bookInfos -> sanitizeBookInfos(author, bookInfos)).toList();
                registered += bookService.registerBooksByAuthor(author, bookBatch).size();
            }
        }
    }

    public static RandomBookRegister of(InputStream ressource, BookService bookService, BookApiService bookApiService) throws IOException {
        try(var reader = new BufferedReader(new InputStreamReader(ressource))) {
            var authors = reader.lines().filter(line -> !line.isEmpty()).toList();
            return new RandomBookRegister(authors, bookService, bookApiService);
        }
    }

    private static class BookInfosSanitizer {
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

        private BookInfosSanitizer title(String title) {
            this.title = Objects.requireNonNull(title);
            return this;
        }

        private BookInfosSanitizer author(String author) {
            this.author = Objects.requireNonNull(author);
            return this;
        }

        private BookInfosSanitizer publisher(String publisher) {
            this.publisher = Objects.requireNonNullElse(publisher, "Unknown");
            return this;
        }

        private BookInfosSanitizer publishedYear(Integer publishedYear) {
            this.publishedYear = Objects.requireNonNullElse(publishedYear, 0);
            return this;
        }

        private BookInfosSanitizer pagesCount(Integer pagesCount) {
            this.pagesCount = Objects.requireNonNullElse(pagesCount, 0);
            return this;
        }

        private BookInfosSanitizer isbn10(String isbn10) {
            this.isbn10 = isbn10;
            return this;
        }

        private BookInfosSanitizer isbn13(String isbn13) {
            this.isbn13 = isbn13;
            return this;
        }

        private BookInfosSanitizer description(String description) {
            if (description != null) {
                this.description = description.substring(0, Math.min(description.length(), Book.MAX_DESCRIPTION_LENGTH));
            }
            return this;
        }

        private BookInfosSanitizer cover(byte[] cover) {
            if (cover != null) {
                try {
                    this.cover = ImageUtils.resizeImage(cover);
                } catch (IOException e) {
                    LOGGER.warn("Could not resize cover", e);
                    this.cover = null;
                }
            }
            return this;
        }

        private BookInfosSanitizer categories(Set<String> categories) {
            if (categories == null) {
                this.categories = Set.of();
            } else {
                this.categories = categories.stream()
                        .filter(category -> category.length() >= Category.MIN_CATEGORY_NAME_LENGTH && category.length() <= Category.MAX_CATEGORY_NAME_LENGTH)
                        .limit(Book.MAX_CATEGORY_NUMBER).collect(Collectors.toUnmodifiableSet());
            }
            return this;
        }

        private BookInfos sanitize() {
            return new BookInfos(title, author, publisher, publishedYear, pagesCount, isbn10, isbn13, description, cover, categories);
        }

        private static BookInfosSanitizer with() {
            return new BookInfosSanitizer();
        }
    }
}
