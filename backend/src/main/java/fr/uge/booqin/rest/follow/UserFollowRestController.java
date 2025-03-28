package fr.uge.booqin.rest.follow;

import fr.uge.booqin.service.follow.UserFollowService;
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
/// The `UserFollowRestController` class is a REST controller that handles HTTP requests
/// related to user following operations.
/// </summary>
@RestController
@RequestMapping("/api/v1")
public class UserFollowRestController {

    private final UserFollowService userFollowService;
    private final UserService userService;

    public UserFollowRestController(UserFollowService userFollowService, UserService userService) {
        this.userFollowService = userFollowService;
        this.userService = userService;
    }

    /// <summary>
    /// Toggles subscription status between the authenticated user and another user.
    /// </summary>
    /// <returns>
    /// ResponseEntity with:
    /// - 200 OK and a message indicating the new subscription status ("Subscribed successfully" or "Unsubscribed successfully")
    /// - 401 UNAUTHORIZED if not authenticated (handled by Spring Security)
    /// </returns>
    /// <exception cref="UsernameNotFoundException">
    /// Thrown when the authenticated user cannot be found in the system
    /// </exception>
    @PostMapping("/subscribeUser")
    public ResponseEntity<Map<String, String>> subscribe(@RequestParam("followedId") Long followedId, Principal principal) {
        var user = userService.findByUsername(principal.getName())
                .orElseThrow(() -> new UsernameNotFoundException("User not found during follow"));

        if (userFollowService.subscribeOrUnsubscribeToUser(user, followedId)) {
            return ResponseEntity.ok(Map.of("message", "Unsubscribed successfully"));
        }
        return ResponseEntity.ok(Map.of("message", "Subscribed successfully"));
    }
}