package fr.uge.booqin.rest.book;

import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.repository.book.BookRepository;
import fr.uge.booqin.service.book.WaitingListService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/// REST controller for managing waiting list subscriptions for books.
///
/// ## Endpoint
/// - `POST /api/v1/books/notify/toggle/{id}`
@RestController
@RequestMapping("/api/v1")
@AllArgsConstructor
public class WaitingListRestController {
    private final WaitingListService waitingListService;
    private final BookRepository bookRepository;

    /// Toggles the waiting list status for the authenticated user on a given book.
    ///
    /// @param bookId The ID of the book to toggle.
    /// @param user The authenticated user.
    /// @return A `ResponseEntity` containing the new toggle state.
    @PostMapping("/books/notify/toggle/{id}")
    public ResponseEntity<?> registerWaitingList(@PathVariable("id") long bookId, @AuthenticationPrincipal User user) {
        bookRepository.findById(bookId).orElseThrow(() -> new BookNotFoundException(bookId));
        var toggle = waitingListService.toggleWaitingList(bookId, user.getUsername());
        return ResponseEntity.ok(toggle);
    }
}
