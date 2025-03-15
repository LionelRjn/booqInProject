package fr.uge.booqin.controller.follow;

import fr.uge.booqin.model.book.BookDetailsDTO;
import fr.uge.booqin.model.collection.CollectionDTO;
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

@AllArgsConstructor
@Controller
public class SubscriptionController {

    private final CollectionFollowService collectionFollowService;
    private final BookFollowService bookFollowService;
    private final UserFollowService userFollowService;
    private final UserService userService;

    @GetMapping("/my-subscriptions")
    public String mySubscriptions(Model model, Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }
        var user = userService.findByUsername(principal.getName())
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur non trouvé"));
        var userDetailsDTO = UserDetailsDTO.from(user);

        var followedUsers = userFollowService.findFollows(user).stream()
                .map(UserDetailsDTO::from)
                .toList();

        var followedBooks = bookFollowService.findFollows(user).stream()
                .map(x -> BookDetailsDTO.from(x, 0))
                .toList();

        System.out.println("number of books " + followedBooks.size());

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