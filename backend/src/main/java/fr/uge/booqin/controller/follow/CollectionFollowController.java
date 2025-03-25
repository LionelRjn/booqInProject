package fr.uge.booqin.controller.follow;

import fr.uge.booqin.service.follow.CollectionFollowService;
import fr.uge.booqin.service.collection.CollectionService;
import fr.uge.booqin.service.user.UserService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;

/**
 * Controller for managing collection follow actions (subscribing or unsubscribing to a collection).
 */
@AllArgsConstructor
@Controller
public class CollectionFollowController {

    private CollectionFollowService collectionFollowService;
    private UserService userService;
    private CollectionService collectionService;


    /**
     * Handles the subscription or unsubscription of a user to a collection.
     * Redirects the user back to the current page after the action.
     *
     * @param collectionId       ID of the collection to subscribe or unsubscribe to
     * @param principal          Information about the currently logged-in user
     * @param request            HTTP request to retrieve the previous page's URL
     * @return                  Redirection to the previous page after the action
     * @throws UsernameNotFoundException If the user is not found in the system
     * @throws RuntimeException If the collection is not found
     */
    @PostMapping("/subscribeCollection")
    public String subscribe(@RequestParam("collectionId") Long collectionId, Principal principal, HttpServletRequest request) {
        if (principal == null) {
            System.out.println("enter in condition");
            return "redirect:/login";
        }
        var user = userService.findByUsername(principal.getName()).orElseThrow(() -> new UsernameNotFoundException("User not found during collection follow"));

        var collection = collectionService.findById(collectionId).orElseThrow(() -> new RuntimeException("Collection not found"));

        if (collectionFollowService.isFollowing(user, collection)) {
            collectionFollowService.unsubscribe(user, collection);
        } else {
            collectionFollowService.subscribe(user, collection);
        }


        String currentUrl = request.getHeader("Referer");
        return "redirect:" + currentUrl;  // Redirection vers la page courante

    }
}
