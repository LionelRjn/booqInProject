package fr.uge.booqin.api;

import fr.uge.booqin.controller.book.BookInfos;
import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.service.book.BookService;
import fr.uge.booqin.utils.ImageUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.time.LocalDate;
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
        var description = bookInfos.description();
        if (description != null) {
            description = description.substring(0, Math.min(bookInfos.description().length(), Book.MAX_DESCRIPTION_LENGTH));
        }
        var publisher = bookInfos.publisher();
        if (publisher == null) {
            publisher = "Unknown";
        }
        var cover = bookInfos.cover();
        if (cover != null) {
            try {
                cover = ImageUtils.resizeImage(cover);
            } catch (IOException e) {
                LOGGER.error("Could not resize cover", e);
                cover = null;
            }
        }
        var publishedYear = bookInfos.publishedYear();
        if (publishedYear == null) {
            publishedYear = 0;
        }
        var categories = bookInfos.categories().stream().limit(Book.MAX_CATEGORY_NUMBER).collect(Collectors.toUnmodifiableSet());
        return new BookInfos(bookInfos.title(), author, publisher, publishedYear,
                bookInfos.pagesCount(), bookInfos.isbn(), description, cover, categories);
    }

    public void enrichDatabaseWithBooks() {
        LOGGER.info("Registering books...");
        var authors = getAuthorsToProcess();
        for (var author : authors) {
            var page = 0;
            var registered = 0;
            while (registered == 0) {
                page++;
                var books = bookApiService.searchBooksByAuthor(author, page);
                if (books.isEmpty()) {
                    LOGGER.warn("No books found for author {} (page {})", author, page);
                    break;
                }
                var bookBatch = books.stream().map(bookInfos -> sanitizeBookInfos(author, bookInfos)).toList();
                registered += bookService.registerBooksByAuthorIfNotExists(author, bookBatch);
            }
        }
    }

    public static RandomBookRegister of(InputStream ressource, BookService bookService, BookApiService bookApiService) throws IOException {
        try(var reader = new BufferedReader(new InputStreamReader(ressource))) {
            var authors = reader.lines().filter(line -> !line.isEmpty()).toList();
            return new RandomBookRegister(authors, bookService, bookApiService);
        }
    }
}
