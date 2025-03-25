package fr.uge.booqin.controller.follow;

import fr.uge.booqin.service.follow.UserFollowService;
import fr.uge.booqin.service.user.UserService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;

/**
 * Controller for managing user follow actions (subscribing or unsubscribing to another user).
 */
@AllArgsConstructor
@Controller
public class UserFollowController {

    private UserFollowService userFollowService;
    private UserService userService;

    /**
     * Handles the subscription or unsubscription of a user to another user.
     * Redirects the user back to the current page or the followed user's page after the action.
     *
     * @param followedId         ID of the user to follow or unfollow
     * @param principal          Information about the currently logged-in user
     * @param request            HTTP request to retrieve the previous page's URL
     * @return                  Redirection to the previous page or the followed user's page
     * @throws UsernameNotFoundException If the user or followed user is not found
     */
    @PostMapping("/subscribe")
    public String subscribe(@RequestParam("followedId") Long followedId, Principal principal, HttpServletRequest request) {
        if (principal == null) {
            System.out.println("enter in condition");
            return "redirect:/login";
        }
        var user = userService.findByUsername(principal.getName()).orElseThrow(() -> new UsernameNotFoundException("User not found during follow"));
        var followed = userService.findById(followedId).orElseThrow(() -> new UsernameNotFoundException("User not found during follow"));

        if (userFollowService.isFollowing(user, followed)) {
            userFollowService.unsubscribe(user, followed);
        } else {
            userFollowService.subscribe(user, followed);
        }


        String currentUrl = request.getHeader("Referer");
        return "redirect:" + (currentUrl != null ? currentUrl : "/users/" + followedId);  // Redirection vers la page courante ou fallback
    }
}
