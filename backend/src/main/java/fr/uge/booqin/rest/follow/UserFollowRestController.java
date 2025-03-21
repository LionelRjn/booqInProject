package fr.uge.booqin.rest.follow;

import fr.uge.booqin.service.follow.UserFollowService;
import fr.uge.booqin.service.user.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class UserFollowRestController {

    private final UserFollowService userFollowService;
    private final UserService userService;

    public UserFollowRestController(UserFollowService userFollowService, UserService userService) {
        this.userFollowService = userFollowService;
        this.userService = userService;
    }

    @PostMapping("/subscribeUser")
    public ResponseEntity<Map<String, String>> subscribe(@RequestParam("followedId") Long followedId, Principal principal) {
        if (principal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "User is not authenticated"));
        }

        var user = userService.findByUsername(principal.getName())
                .orElseThrow(() -> new UsernameNotFoundException("User not found during follow"));

        var followed = userService.findById(followedId)
                .orElseThrow(() -> new UsernameNotFoundException("User not found during follow"));

        if (userFollowService.isFollowing(user, followed)) {
            userFollowService.unsubscribe(user, followed);
            return ResponseEntity.ok(Map.of("message", "Unsubscribed successfully"));
        } else {
            userFollowService.subscribe(user, followed);
            return ResponseEntity.ok(Map.of("message", "Subscribed successfully"));
        }
    }
}