package fr.uge.booqin.controller.book;

import fr.uge.booqin.repository.book.BookRepository;
import fr.uge.booqin.rest.book.BookNotFoundException;
import fr.uge.booqin.service.book.WaitingListService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import java.security.Principal;

/// Controller for managing waiting list subscriptions for books.
///
/// ## Endpoint
/// - `POST /books/notify/toggle/{id}`
@Controller
@AllArgsConstructor
public class WaitingListController {
    private final WaitingListService waitingListService;
    private final BookRepository bookRepository;

    /// Toggles the waiting list status for a book for the authenticated user.
    ///
    /// @param bookId The ID of the book to toggle the waiting list subscription.
    /// @param principal The authenticated user making the request.
    /// @return Redirects to the book details view.
    @PostMapping("/books/notify/toggle/{id}")
    public String registerWaitingList(@PathVariable("id") long bookId, Principal principal) {
        bookRepository.findById(bookId).orElseThrow(() -> new BookNotFoundException(bookId));
        waitingListService.toggleWaitingList(bookId, principal.getName());
        return "redirect:/books/" + bookId;
    }
}
