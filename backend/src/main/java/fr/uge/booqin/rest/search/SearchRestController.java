package fr.uge.booqin.rest.search;

import fr.uge.booqin.model.search.Search;
import fr.uge.booqin.model.search.SearchResult;
import fr.uge.booqin.service.search.SearchStrategyFactory;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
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

    private final SearchStrategyFactory searchStrategyFactory;

    /// <summary>
    /// Handles POST requests to perform a search operation.
    /// </summary>
    /// <exception cref="ResponseStatusException">
    /// - HTTP 400 if search request is invalid
    /// </exception>
    @PostMapping("search")
    public SearchResult search(@Valid @RequestBody Search search, Principal principal) {
        if (search == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Search is required");
        }
        return searchStrategyFactory.getStrategy(principal).search(search);
    }
}
