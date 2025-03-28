package fr.uge.booqin.rest.follow;

import fr.uge.booqin.service.collection.CollectionService;
import fr.uge.booqin.service.follow.CollectionFollowService;
import fr.uge.booqin.service.user.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.Map;

/// <summary>
/// The `CollectionFollowRestController` class is a REST controller that handles HTTP requests
/// related to collection following functionality.
/// </summary>
@RestController
@RequestMapping("/api/v1")
public class CollectionFollowRestController {

    private final CollectionFollowService collectionFollowService;
    private final UserService userService;
    private final CollectionService collectionService;

    public CollectionFollowRestController(CollectionFollowService collectionFollowService, UserService userService, CollectionService collectionService) {
        this.collectionFollowService = collectionFollowService;
        this.userService = userService;
        this.collectionService = collectionService;
    }

    /// <summary>
    /// Handles POST requests to toggle collection subscription status.
    /// </summary>
    /// <returns>
    /// ResponseEntity with:
    /// - 200 OK and success message for successful operations
    /// - 401 UNAUTHORIZED for unauthenticated requests
    /// </returns>
    /// <exception cref="UsernameNotFoundException">Thrown when authenticated user cannot be found</exception>
    /// <exception cref="IllegalArgumentException">Thrown when specified collection cannot be found</exception>
    @PostMapping("/subscribeCollection")
    public ResponseEntity<Map<String, String>> subscribe(@RequestParam("collectionId") Long collectionId, Principal principal) {
        var user = userService.findByUsername(principal.getName())
                .orElseThrow(() -> new UsernameNotFoundException("User not found during collection follow"));

        var collection = collectionService.findById(collectionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Collection not found"));

        if (collectionFollowService.isFollowing(user, collection)) {
            collectionFollowService.unsubscribe(user, collection);
            return ResponseEntity.ok(Map.of("message", "Unsubscribed successfully"));
        } else {
            collectionFollowService.subscribe(user, collection);
            return ResponseEntity.ok(Map.of("message", "Subscribed successfully"));
        }
    }
}