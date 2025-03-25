package fr.uge.booqin.controller.follow;

import fr.uge.booqin.model.book.BookDetailsDTO;
import fr.uge.booqin.model.collection.CollectionDTO;
import fr.uge.booqin.model.follow.FollowUserDetailsDTO;
import fr.uge.booqin.model.user.UserDetailsDTO;
import fr.uge.booqin.service.follow.BookFollowService;
import fr.uge.booqin.service.follow.CollectionFollowService;
import fr.uge.booqin.service.follow.UserFollowService;
import fr.uge.booqin.service.user.UserService;
import lombok.AllArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;
import java.util.stream.Collectors;

/**
 * Controller for managing the user's subscriptions (users, books, and collections they follow).
 */
@AllArgsConstructor
@Controller
public class SubscriptionController {

    private final CollectionFollowService collectionFollowService;
    private final BookFollowService bookFollowService;
    private final UserFollowService userFollowService;
    private final UserService userService;

    /**
     * Retrieves and displays all the current user's subscriptions (followed users, books, and collections).
     * Redirects to the login page if the user is not logged in.
     *
     * @param model     Model for the view, used to pass the data to the frontend
     * @param principal Information about the currently logged-in user
     * @return          The view name for displaying the user's subscriptions
     * @throws UsernameNotFoundException If the user is not found in the system
     */
    @GetMapping("/my-subscriptions")
    public String mySubscriptions(Model model, Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }
        var user = userService.findByUsername(principal.getName())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        var userDetailsDTO = UserDetailsDTO.from(user);

        var followedUsers = userFollowService.findFollows(user).stream()
                .map(FollowUserDetailsDTO::from)
                .toList();

        var followedBooks = bookFollowService.findFollows(user).stream()
                .map(x -> BookDetailsDTO.from(x, 0))
                .toList();

        var col = collectionFollowService.findFollows(user).stream().map(x -> x.getId() + x.getFollowers().stream().map(y -> y.getUser().getUsername()).collect(Collectors.joining(","))).collect(Collectors.joining(","));

        var followedCollections = collectionFollowService.findFollows(user).stream()
                .map(CollectionDTO::from)
                .toList();


        model.addAttribute("user", userDetailsDTO);
        model.addAttribute("followedUsers", followedUsers);
        model.addAttribute("followedBooks", followedBooks);
        model.addAttribute("followedCollections", followedCollections);

        return "follow/subscriptions";
    }
}