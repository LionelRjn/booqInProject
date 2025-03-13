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


@AllArgsConstructor
@Controller
public class BookFollowController {

    private BookFollowService bookFollowService;
    private UserService userService;
    private BookService bookService;

    @PostMapping("/subscribeBook")
    public String subscribe(@RequestParam("bookId") Long bookId, Principal principal, HttpServletRequest request) {
        if (principal == null) {
            System.out.println("enter in condition");
            return "redirect:/login";
        }

        var user = userService.findByUsername(principal.getName()).orElseThrow(() -> new UsernameNotFoundException("User not found during book follow"));
        var book = bookService.findById(bookId).orElseThrow(() -> new RuntimeException("Book not found"));

        if (bookFollowService.isFollowing(user, book)) {
            bookFollowService.unsubscribe(user, book);
        } else {
            bookFollowService.subscribe(user, book);
        }


        String currentUrl = request.getHeader("Referer");
        return "redirect:" + (currentUrl != null ? currentUrl : "/books/" + bookId);  // Redirection vers la page courante ou fallback
    }
}
