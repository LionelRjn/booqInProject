package fr.uge.booqin.controller.follow;

import fr.uge.booqin.service.follow.UserFollowService;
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
/// The `UserFollowController` class is a web controller that handles
/// user follow/unfollow actions between users.
/// </summary>
@AllArgsConstructor
@Controller
public class UserFollowController {

  private UserFollowService userFollowService;
  private UserService userService;

  /// <summary>
  /// Toggles subscription status between the authenticated user and another user.
  /// </summary>
  /// <returns>
  /// Redirection to:
  /// - The previous page if Referer header exists
  /// - The followed user's profile page (/users/{id}) if no Referer
  /// - Login page if user is not authenticated
  /// </returns>
  @PostMapping("/subscribe")
  public String subscribe(@RequestParam("followedId") Long followedId, Principal principal, HttpServletRequest request) {
    var user = userService.findByUsername(principal.getName())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found during follow"));
    var followed = userService.findById(followedId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found during follow"));

    if (userFollowService.isFollowing(user, followed)) {
      userFollowService.unsubscribe(user, followed);
    } else {
      userFollowService.subscribe(user, followed);
    }

    String currentUrl = request.getHeader("Referer");
    return "redirect:" + (currentUrl != null ? currentUrl : "/users/" + followedId);
  }
}