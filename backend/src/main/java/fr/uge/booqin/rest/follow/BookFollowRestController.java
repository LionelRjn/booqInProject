package fr.uge.booqin.rest.follow;

import fr.uge.booqin.service.follow.BookFollowService;
import fr.uge.booqin.service.book.BookService;
import fr.uge.booqin.service.user.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;


import java.security.Principal;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class BookFollowRestController {

    private final BookFollowService bookFollowService;
    private final UserService userService;
    private final BookService bookService;

    public BookFollowRestController(BookFollowService bookFollowService, UserService userService, BookService bookService) {
        this.bookFollowService = bookFollowService;
        this.userService = userService;
        this.bookService = bookService;
    }

    @PostMapping("/subscribeBook")
    public ResponseEntity<Map<String, String>> subscribe(@RequestParam("bookId") Long bookId, Principal principal) {
        if (principal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "User is not authenticated"));
        }

        var user = userService.findByUsername(principal.getName())
                .orElseThrow(() -> new UsernameNotFoundException("User not found during book follow"));

        var book = bookService.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found"));

        if (bookFollowService.isFollowing(user, book)) {
            bookFollowService.unsubscribe(user, book);
            return ResponseEntity.ok(Map.of("message", "Unsubscribed successfully"));
        } else {
            bookFollowService.subscribe(user, book);
            return ResponseEntity.ok(Map.of("message", "Subscribed successfully"));
        }
    }
}
