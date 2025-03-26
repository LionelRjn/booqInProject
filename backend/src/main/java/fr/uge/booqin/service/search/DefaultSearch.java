package fr.uge.booqin.service.search;

import fr.uge.booqin.hibernate.entity.user.Authority;
import fr.uge.booqin.model.search.*;
import fr.uge.booqin.service.book.BookService;
import fr.uge.booqin.service.collection.CollectionService;
import fr.uge.booqin.service.user.UserService;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Objects;

/// <summary>
/// The `DefaultSearch` class implements the `SearchStrategy` interface to provide
/// standard search functionality for regular users. This implementation provides
/// basic search capabilities with access restricted to public content only.
/// </summary>
@Service
@AllArgsConstructor
public class DefaultSearch implements SearchStrategy {

    private final BookService bookService;
    private final CollectionService collectionService;
    private final UserService userService;

    /// <summary>
    /// Performs a search operation with standard user privileges.
    /// </summary>
    @Override
    @Transactional
    public SearchResult search(Search search) {
        Objects.requireNonNull(search);
        var books = bookService.search(search).stream().map(BookSearchDTO::from).toList();
        var collections = collectionService.search(search).stream().map(BookCollectionSearchDTO::from).toList();
        var users = userService.search(search).stream().map(UserSearchDTO::from).toList();
        return new SearchResult(books, collections, users);
    }
}