package fr.uge.booqin.controller.follow;

import fr.uge.booqin.service.follow.BookFollowService;
import fr.uge.booqin.service.book.BookService;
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
/// The `BookFollowController` class handles HTTP requests related to book following functionality.
/// </summary>
@AllArgsConstructor
@Controller
public class BookFollowController {

  private BookFollowService bookFollowService;
  private UserService userService;

  /// <summary>
  /// Handles POST requests to toggle book subscription status for the current user.
  /// </summary>
  /// <returns>
  /// - Redirect to login page for unauthenticated users
  /// - Redirect to previous page (if available) after successful operation
  /// - Redirect to book details page if no referrer is available
  /// </returns>
  /// <exception cref="UsernameNotFoundException">Thrown if the authenticated user cannot be found in the system.</exception>
  @PostMapping("/subscribeBook")
  public String subscribe(@RequestParam("bookId") Long bookId, Principal principal, HttpServletRequest request) {
    var user = userService.findByUsername(principal.getName()).orElseThrow(() -> new UsernameNotFoundException("User not found during book follow"));
    bookFollowService.subscribeOrUnsubscribeToBook(user, bookId);

    String currentUrl = request.getHeader("Referer");
    return "redirect:" + (currentUrl != null ? currentUrl : "/books/" + bookId);
  }
}