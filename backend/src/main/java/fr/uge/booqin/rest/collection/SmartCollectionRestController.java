package fr.uge.booqin.rest.collection;

import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.model.collection.BookCollectionCreationResultDTO;
import fr.uge.booqin.model.collection.SmartCollectionCriteria;
import fr.uge.booqin.service.user.EmptySearchException;
import fr.uge.booqin.service.user.UserService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;

/// <summary>
/// The `SmartCollectionRestController` class is a REST controller responsible for handling HTTP requests
/// related to the creation of smart collections. It exposes an endpoint to create smart collections
/// based on user-defined criteria.
/// </summary>

@RestController
@AllArgsConstructor
@RequestMapping("/api/v1")
public class SmartCollectionRestController {

    private final UserService userService;

    /// <summary>
    /// Handles POST requests to the `/api/v1/smart-collection` endpoint.
    /// This method creates a smart collection for the authenticated user based on the provided criteria.
    /// </summary>
    /// <returns>
    /// A `BookCollectionCreationResultDTO` object containing the result of the creation process.
    /// - If successful, it includes the ID and title of the created collection and a success flag.
    /// - If no books match the criteria, it returns a result with a failure flag.
    /// </returns>
    /// <exception cref="ResponseStatusException">
    /// - Thrown with status `HttpStatus.BAD_REQUEST` if the criteria is invalid or null.
    /// - Thrown with status `HttpStatus.BAD_REQUEST` if the user is not authenticated.
    /// </exception>
    @PostMapping("smart-collection")
    public BookCollectionCreationResultDTO createSmartCollectionFromCriteria(@Valid @RequestBody SmartCollectionCriteria criteria, @AuthenticationPrincipal User user) {
        if (criteria == null || !criteria.isValid()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Valid Criteria is required");
        }
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Authentication is required");
        }
        BookCollectionCreationResultDTO bookCollectionCreationResultDTO;
        try {
            var createdCollection = userService.createSmartCollection(user.getUsername(), criteria);
            bookCollectionCreationResultDTO = new BookCollectionCreationResultDTO(createdCollection.getId(), createdCollection.getTitle(), true);
        } catch (EmptySearchException e) {
            bookCollectionCreationResultDTO = new BookCollectionCreationResultDTO(null, null, false);
        }
        return bookCollectionCreationResultDTO;
    }
}
