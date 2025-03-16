package fr.uge.booqin.api;

import fr.uge.booqin.controller.book.BookInfos;
import fr.uge.booqin.service.book.BookService;
import lombok.extern.slf4j.Slf4j;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.*;

@Slf4j
public class RandomBookRegister {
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
        log.info("Registering books...");
        var authors = getAuthorsToProcess();
        for (var author : authors) {
            log.info("Author: {}", author);
            var page = 0;
            var registered = 0;
            while (registered == 0) {
                page++;
                log.info("Page: {}", page);
                var books = bookApiService.searchBooksByAuthor(author, page);
                if (books.isEmpty()) {
                    log.warn("No books found for author {}", author);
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
}
