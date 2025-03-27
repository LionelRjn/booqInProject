package fr.uge.booqin.service.search;

import fr.uge.booqin.model.search.*;
import fr.uge.booqin.service.book.BookService;
import fr.uge.booqin.service.collection.CollectionService;
import fr.uge.booqin.service.user.UserService;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Objects;

/// <summary>
/// The `AdminSearch` class implements the `SearchStrategy` interface to provide
/// search functionality with administrative privileges. This implementation allows
/// access to private collections and additional search capabilities not available
/// to regular users.
/// </summary>
@Service
@AllArgsConstructor
public class AdminSearchStrategy implements SearchStrategy {

    private final BookService bookService;
    private final CollectionService collectionService;
    private final UserService userService;

    /// <summary>
    /// Performs a search operation with administrative privileges.
    /// </summary>
    @Override
    @Transactional
    public SearchResult search(Search search) {
        Objects.requireNonNull(search);
        var books = bookService.search(search).stream().map(BookSearchDTO::from).toList();
        var collections = collectionService.searchIncludingPrivate(search).stream().map(BookCollectionSearchDTO::from).toList();
        var users = userService.search(search).stream().map(UserSearchDTO::from).toList();
        return new SearchResult(books, collections, users);
    }
}