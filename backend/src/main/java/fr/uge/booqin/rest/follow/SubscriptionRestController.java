package fr.uge.booqin.rest.follow;

import fr.uge.booqin.model.book.BookDetailsDTO;
import fr.uge.booqin.model.collection.CollectionDTO;
import fr.uge.booqin.model.follow.FollowUserDetailsDTO;
import fr.uge.booqin.model.follow.SubscriptionsResponse;
import fr.uge.booqin.model.user.UserDetailsDTO;
import fr.uge.booqin.service.follow.BookFollowService;
import fr.uge.booqin.service.follow.CollectionFollowService;
import fr.uge.booqin.service.follow.UserFollowService;
import fr.uge.booqin.service.user.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;
import java.util.Map;

/// <summary>
/// The `SubscriptionRestController` class is a REST controller that handles HTTP requests
/// related to user subscriptions.
/// </summary>
@RestController
@RequestMapping("/api/v1")
public class SubscriptionRestController {

    private final CollectionFollowService collectionFollowService;
    private final BookFollowService bookFollowService;
    private final UserFollowService userFollowService;
    private final UserService userService;

    public SubscriptionRestController(CollectionFollowService collectionFollowService, BookFollowService bookFollowService, UserFollowService userFollowService, UserService userService) {
        this.collectionFollowService = collectionFollowService;
        this.bookFollowService = bookFollowService;
        this.userFollowService = userFollowService;
        this.userService = userService;
    }

    /// <summary>
    /// Retrieves all subscriptions for the authenticated user.
    /// </summary>
    /// <returns>
    /// ResponseEntity with:
    /// - 200 OK and SubscriptionsResponse containing all subscriptions
    /// - 401 UNAUTHORIZED if not authenticated (handled by Spring Security)
    /// </returns>
    /// <exception cref="UsernameNotFoundException">Thrown when authenticated user cannot be found</exception>
    @GetMapping("/my-subscriptions")
    public ResponseEntity<SubscriptionsResponse> mySubscriptions(Principal principal) {
        var user = userService.findByUsername(principal.getName())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        var userDetailsDTO = UserDetailsDTO.from(user);

        var followedUsers = userFollowService.findFollows(user).stream()
                .map(FollowUserDetailsDTO::from)
                .toList();

        var followedBooks = bookFollowService.findFollows(user).stream()
                .map(x -> BookDetailsDTO.from(x, 0, false))
                .toList();

        var followedCollections = collectionFollowService.findFollows(user).stream()
                .map(CollectionDTO::from)
                .toList();

        return ResponseEntity.ok(new SubscriptionsResponse(userDetailsDTO, followedUsers, followedBooks, followedCollections));
    }
}