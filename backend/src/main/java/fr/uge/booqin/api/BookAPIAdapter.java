package fr.uge.booqin.api;

import fr.uge.booqin.controller.book.BookInfos;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.stream.Collectors;

import static fr.uge.booqin.hibernate.entity.book.Author.MAX_AUTHOR_NAME_LENGTH;
import static fr.uge.booqin.hibernate.entity.book.Book.*;

public interface BookAPIAdapter {

    default SearchResult searchByISBN(String isbn) {
        return searchBooks(new BookCriteria(null, null, null, isbn, 1));
    }

    default SearchResult searchByAuthor(String author, int page) {
        return searchBooks(new BookCriteria(null, author, null, null, page));
    }

    SearchResult searchBooks(BookCriteria criteria);

    enum Criteria {
        TITLE, AUTHOR, PUBLISHER, ISBN
    }

    record SearchResult(int totalItems, List<BookInfos> bookInfos) {

    }

    SearchResult EMPTY_SEARCH_RESULT = new SearchResult(0, List.of());

    Duration TIMEOUT = Duration.ofSeconds(30L);

    record BookCriteria(
            @Size(max = MAX_TITLE_LENGTH, message = "{bookInfos.name.length}")
            String title,
            @Size(max = MAX_AUTHOR_NAME_LENGTH, message = "{bookInfos.author.length}")
            String author,
            @Size(max = MAX_PUBLISHER_LENGTH, message = "{bookInfos.publisher.length}")
            String publisher,
            @Pattern(regexp = "\\d{9}[0-9X]|\\d{13}|^$", message = "{isbn.pattern}")
            String isbn,
            @Positive
            int page) {

    }

    static String buildQueryRequest(BookCriteria criteria, QueryParametersStrategy strategy) {
        var title = criteria.title();
        var author = criteria.author();
        var publisher = criteria.publisher();
        var isbn = criteria.isbn();

        if (StringUtils.hasText(isbn)) {
            return strategy.getParameterName(Criteria.ISBN) + isbn;
        }

        var parameters = new LinkedHashMap<String, String>();

        if (StringUtils.hasText(title)) {
            parameters.put(strategy.getParameterName(Criteria.TITLE), title);
        }
        if (StringUtils.hasText(author)) {
            parameters.put(strategy.getParameterName(Criteria.AUTHOR), author);
        }
        if (StringUtils.hasText(publisher)) {
            parameters.put(strategy.getParameterName(Criteria.PUBLISHER), publisher);
        }
        return parameters.entrySet().stream()
                .map(entry -> entry.getKey() + entry.getValue())
                .collect(Collectors.joining(strategy.getQueryParameterSeparator()));
    }

}
