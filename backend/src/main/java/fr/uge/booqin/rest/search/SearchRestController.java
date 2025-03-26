package fr.uge.booqin.rest.search;

import fr.uge.booqin.service.book.BookService;
import fr.uge.booqin.service.collection.CollectionService;
import fr.uge.booqin.service.search.SearchFactory;
import fr.uge.booqin.service.user.UserService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import fr.uge.booqin.model.search.*;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;

/// <summary>
/// The `SearchRestController` class is a REST controller that provides an API endpoint
/// to perform searches across books, collections, and users with role-based access control.
/// </summary>
@RestController
@AllArgsConstructor
@RequestMapping("/api/v1")
public class SearchRestController {

    private final SearchFactory searchFactory;

    /// <summary>
    /// Handles POST requests to perform a search operation.
    /// </summary>
    /// <exception cref="ResponseStatusException">
    /// - HTTP 400 if search request is invalid
    /// - HTTP 401 if user is not authenticated
    /// </exception>
    @PostMapping("search")
    public SearchResult search(@Valid @RequestBody Search search, Principal principal) {
        if (search == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Search is required");
        }
        if (principal == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Login is required");
        }
        return searchFactory.getStrategy(principal).search(search);
    }
}
