package fr.uge.booqin.rest.follow;

import fr.uge.booqin.service.collection.CollectionService;
import fr.uge.booqin.service.follow.CollectionFollowService;
import fr.uge.booqin.service.user.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Map;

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

    @PostMapping("/subscribeCollection")
    public ResponseEntity<Map<String, String>> subscribe(@RequestParam("collectionId") Long collectionId, Principal principal) {
        if (principal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "User is not authenticated"));
        }

        var user = userService.findByUsername(principal.getName())
                .orElseThrow(() -> new UsernameNotFoundException("User not found during collection follow"));

        var collection = collectionService.findById(collectionId)
                .orElseThrow(() -> new RuntimeException("Collection not found"));

        if (collectionFollowService.isFollowing(user, collection)) {
            collectionFollowService.unsubscribe(user, collection);
            return ResponseEntity.ok(Map.of("message", "Unsubscribed successfully"));
        } else {
            collectionFollowService.subscribe(user, collection);
            return ResponseEntity.ok(Map.of("message", "Subscribed successfully"));
        }
    }
}