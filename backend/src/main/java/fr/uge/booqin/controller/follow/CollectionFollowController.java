package fr.uge.booqin.controller.follow;

import fr.uge.booqin.service.follow.CollectionFollowService;
import fr.uge.booqin.service.collection.CollectionService;
import fr.uge.booqin.service.user.UserService;
import lombok.AllArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;

@AllArgsConstructor
@Controller
public class CollectionFollowController {

    private CollectionFollowService collectionFollowService;
    private UserService userService;
    private CollectionService collectionService;

    @PostMapping("/subscribeCollection")
    public String subscribe(@RequestParam("collectionId") Long collectionId, Principal principal) {
        var user = userService.findByUsername(principal.getName()).orElseThrow(() -> new UsernameNotFoundException("User not found during collection follow"));
        var collection = collectionService.findById(collectionId).orElseThrow(() -> new RuntimeException("Collection not found"));

        if (collectionFollowService.isFollowing(user, collection)) {
            collectionFollowService.unsubscribe(user, collection);  // Désabonnement
        } else {
            collectionFollowService.subscribe(user, collection);  // Abonnement
        }
        return "redirect:/collection/" + collectionId;
    }
}
