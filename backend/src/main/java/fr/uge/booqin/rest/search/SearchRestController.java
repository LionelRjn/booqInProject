package fr.uge.booqin.rest.search;

import fr.uge.booqin.service.book.BookService;
import fr.uge.booqin.service.collection.CollectionService;
import fr.uge.booqin.service.user.UserService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import fr.uge.booqin.model.search.*;
import org.springframework.web.server.ResponseStatusException;

/// <summary>
/// The `SearchRestController` class is a REST controller that provides an API endpoint
/// to perform searches across books, collections, and users.
/// </summary>
@RestController
@AllArgsConstructor
@RequestMapping("/api/v1")
public class SearchRestController {

    private final BookService bookService;
    private final CollectionService collectionService;
    private final UserService userService;

    /// <summary>
    /// Handles POST requests to the `/api/v1/search` endpoint.
    /// This method performs a search across books, collections, and users based on the provided search criteria.
    /// </summary>
    /// <returns>
    /// A `SearchResult` object containing the search results for books, collections, and users.
    /// </returns>
    /// <exception cref="ResponseStatusException">
    /// Thrown with status `HttpStatus.BAD_REQUEST` if the search object is null.
    /// </exception>
    @PostMapping("search")
    public SearchResult search(@Valid @RequestBody Search search) {
        if (search == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Search is required");
        }
        var books = bookService.search(search).stream().map(BookSearchDTO::from).toList();
        var collections = collectionService.search(search).stream().map(BookCollectionSearchDTO::from).toList();
        var users = userService.search(search).stream().map(UserSearchDTO::from).toList();
        return new SearchResult(books, collections, users);
    }
}
