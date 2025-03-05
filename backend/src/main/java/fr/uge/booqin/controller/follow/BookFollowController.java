package fr.uge.booqin.controller.follow;

import fr.uge.booqin.service.follow.BookFollowService;
import fr.uge.booqin.service.book.BookService;
import fr.uge.booqin.service.user.UserService;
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
    public String subscribe(@RequestParam("bookId") Long bookId, Principal principal) {
        var user = userService.findByUsername(principal.getName()).orElseThrow(() -> new UsernameNotFoundException("User not found during book follow"));
        var book = bookService.findById(bookId).orElseThrow(() -> new RuntimeException("Book not found"));

        if (bookFollowService.isFollowing(user, book)) {
            bookFollowService.unsubscribe(user, book);  // Désabonnement
        } else {
            bookFollowService.subscribe(user, book);  // Abonnement
        }
        return "redirect:/books/" + bookId;
    }
}
