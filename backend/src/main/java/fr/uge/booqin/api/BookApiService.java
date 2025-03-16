package fr.uge.booqin.api;

import fr.uge.booqin.controller.book.BookInfos;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/// A service for searching books by author using multiple external book APIs.
///
/// @see BookAPIAdapter
/// @see BookInfos
@Service
public class BookApiService {
    private final List<BookAPIAdapter> apiClients;

    /// Initializes the book API service with a list of external API clients.
    ///
    /// @param apiClients The list of API clients used to fetch book data.
    public BookApiService(List<BookAPIAdapter> apiClients) {
        this.apiClients = Objects.requireNonNull(apiClients);
    }

    /// Searches for books by a given author using multiple external APIs.
    ///
    /// @param author The author's name to search for.
    /// @param page The page number for paginated results.
    /// @return A list of `BookInfos` containing books found across different APIs.
    public List<BookInfos> searchBooksByAuthor(String author, int page) {
        return apiClients.stream()
                .map(api -> api.searchByAuthor(author, page).bookInfos())
                .flatMap(List::stream)
                .toList();
    }

    public Optional<BookInfos> searchBookByISBN(String isbn) {
        return apiClients.stream()
                .map(api -> api.searchByISBN(isbn).bookInfos())
                .flatMap(List::stream)
                .findAny()
                .map(BookInfosSanitizer::sanitize);
    }
}
