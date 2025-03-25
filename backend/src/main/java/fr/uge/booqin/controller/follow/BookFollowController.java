package fr.uge.booqin.controller.follow;

import fr.uge.booqin.service.follow.BookFollowService;
import fr.uge.booqin.service.book.BookService;
import fr.uge.booqin.service.user.UserService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;

/**
 * Controller for managing book follow actions (subscribing or unsubscribing to a book).
 */
@AllArgsConstructor
@Controller
public class BookFollowController {

    private BookFollowService bookFollowService;
    private UserService userService;
    private BookService bookService;

    /**
     * Handles the subscription or unsubscription of a user to a book.
     * Redirects the user back to the current page or the book's detail page after the action.
     *
     * @param bookId             ID of the book to subscribe or unsubscribe to
     * @param principal          Information about the currently logged-in user
     * @param request            HTTP request to retrieve the previous page's URL
     * @return                  Redirection to the previous page or the book's detail page
     * @throws UsernameNotFoundException If the user is not found in the system
     */
    @PostMapping("/subscribeBook")
    public String subscribe(@RequestParam("bookId") Long bookId, Principal principal, HttpServletRequest request) {
        if (principal == null) {
            return "redirect:/login";
        }

        var user = userService.findByUsername(principal.getName()).orElseThrow(() -> new UsernameNotFoundException("User not found during book follow"));
        bookFollowService.subscribeOrUnsubscribeToBook(user, bookId);

        String currentUrl = request.getHeader("Referer");
        return "redirect:" + (currentUrl != null ? currentUrl : "/books/" + bookId);  // Redirection vers la page courante ou fallback
    }
}
