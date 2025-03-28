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
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.stream.Collectors;

/// <summary>
/// Controller for managing and displaying user subscriptions including followed users, books, and collections.
/// </summary>
@AllArgsConstructor
@Controller
public class SubscriptionController {

  private final CollectionFollowService collectionFollowService;
  private final BookFollowService bookFollowService;
  private final UserFollowService userFollowService;
  private final UserService userService;

  /// <summary>
  /// Retrieves and displays all subscriptions for the authenticated user.
  /// </summary>
  /// <returns>
  /// The view template "follow/subscriptions" with populated model attributes
  /// or redirects to login if not authenticated (handled by Spring Security)
  /// </returns>
  /// <exception cref="UsernameNotFoundException">
  /// Thrown when the authenticated user cannot be found in the system
  /// </exception>
  @GetMapping("/my-subscriptions")
  public String mySubscriptions(Model model, Principal principal) {
    var user = userService.findByUsername(principal.getName())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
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

    model.addAttribute("user", userDetailsDTO);
    model.addAttribute("followedUsers", followedUsers);
    model.addAttribute("followedBooks", followedBooks);
    model.addAttribute("followedCollections", followedCollections);

    return "follow/subscriptions";
  }
}