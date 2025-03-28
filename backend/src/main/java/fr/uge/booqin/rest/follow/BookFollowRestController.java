package fr.uge.booqin.rest.follow;

import fr.uge.booqin.service.follow.BookFollowService;
import fr.uge.booqin.service.user.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.Map;

/// <summary>
/// The `BookFollowRestController` class is a REST controller that handles HTTP requests
/// related to book following functionality.
/// </summary>
@RestController
@RequestMapping("/api/v1")
public class BookFollowRestController {

    private final BookFollowService bookFollowService;
    private final UserService userService;

    public BookFollowRestController(BookFollowService bookFollowService, UserService userService) {
        this.bookFollowService = bookFollowService;
        this.userService = userService;
    }

    /// <summary>
    /// Handles POST requests to toggle book subscription status.
    /// </summary>
    /// <returns>
    /// ResponseEntity with:
    /// - 200 OK and success message for successful operations
    /// - 401 UNAUTHORIZED for unauthenticated requests
    /// </returns>
    /// <exception cref="UsernameNotFoundException">Thrown when authenticated user cannot be found</exception>
    /// <exception cref="BookNotFoundException">Thrown when specified book cannot be found</exception>
    @PostMapping("/subscribeBook")
    public ResponseEntity<Map<String, String>> subscribe(@RequestParam("bookId") Long bookId, Principal principal) {
        var user = userService.findByUsername(principal.getName())
                .orElseThrow(() -> new UsernameNotFoundException("User not found during book follow"));

        if (bookFollowService.subscribeOrUnsubscribeToBook(user, bookId)) {
            return ResponseEntity.ok(Map.of("message", "Unsubscribed successfully"));
        }
        return ResponseEntity.ok(Map.of("message", "Subscribed successfully"));
    }
}