package fr.uge.booqin.controller.follow;

import fr.uge.booqin.service.follow.CollectionFollowService;
import fr.uge.booqin.service.collection.CollectionService;
import fr.uge.booqin.service.user.UserService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;

/// <summary>
/// The `CollectionFollowController` class is a web controller that handles
/// collection follow/unfollow actions.
/// </summary>
@AllArgsConstructor
@Controller
public class CollectionFollowController {

  private CollectionFollowService collectionFollowService;
  private UserService userService;
  private CollectionService collectionService;

  /// <summary>
  /// Toggles subscription status between the authenticated user and a collection.
  /// </summary>
  /// <returns>
  /// Redirection to:
  /// - The previous page after successful operation
  /// - Login page if user is not authenticated
  /// </returns>
  /// <exception cref="UsernameNotFoundException">
  /// Thrown when the authenticated user cannot be found in the system
  /// </exception>
  /// <exception cref="RuntimeException">
  /// Thrown when the specified collection cannot be found
  /// </exception>
  @PostMapping("/subscribeCollection")
  public String subscribe(@RequestParam("collectionId") Long collectionId, Principal principal, HttpServletRequest request) {
    var user = userService.findByUsername(principal.getName())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found during collection follow"));
    var collection = collectionService.findById(collectionId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Collection not found"));

    if (collectionFollowService.isFollowing(user, collection)) {
      collectionFollowService.unsubscribe(user, collection);
    } else {
      collectionFollowService.subscribe(user, collection);
    }

    String currentUrl = request.getHeader("Referer");
    return "redirect:" + currentUrl;
  }
}