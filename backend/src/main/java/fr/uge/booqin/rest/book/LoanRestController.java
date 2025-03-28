package fr.uge.booqin.rest.book;

import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.model.book.LoanableBookDTO;
import fr.uge.booqin.model.book.PageDTO;
import fr.uge.booqin.service.book.LoanableBookService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/// REST controller for managing loanable books.
///
/// ## Endpoint
/// - `GET /api/v1/my-collections/to-lend`
/// - `GET /api/v1/my-collections/borrowed`
/// - `POST /api/v1/loans/update-status/{id}`
/// - `POST /api/v1/loans/delete/{id}`
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1")
public class LoanRestController {
    private final LoanableBookService loanableBookService;

    /// Retrieves paginated loanable books owned by the authenticated user.
    ///
    /// @param user The authenticated user.
    /// @param page The requested page number (default `0`).
    /// @param size The number of elements per page (default `10`).
    /// @return A paginated list of loanable books.
    @GetMapping("/my-collections/to-lend")
    public PageDTO<LoanableBookDTO> getToLendCollection(
            @AuthenticationPrincipal User user,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        var validatedSize = Math.max(10, Math.min(size, 20));
        var validatedPage = Math.max(0, page);
        var loanableBooksPage = loanableBookService.fetchToLendCollection(user, validatedPage, validatedSize);
        return PageDTO.from(loanableBooksPage, loanableBook -> LoanableBookDTO.fromEntity(user, loanableBook, LoanableBookDTO.CollectionPage.TO_LEND));
    }

    /// Retrieves paginated books currently borrowed by the authenticated user.
    ///
    /// @param user The authenticated user.
    /// @param page The requested page number (default `0`).
    /// @param size The number of elements per page (default `10`).
    /// @return A paginated list of borrowed books.
    @GetMapping("/my-collections/borrowed")
    public PageDTO<LoanableBookDTO> getBorrowedCollection(
            @AuthenticationPrincipal User user,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        var validatedSize = Math.max(10, Math.min(size, 20));
        var validatedPage = Math.max(0, page);
        var loanableBooksPage = loanableBookService.fetchBorrowedCollection(user, validatedPage, validatedSize);
        return PageDTO.from(loanableBooksPage, loanableBook -> LoanableBookDTO.fromEntity(loanableBook.getOwner(), loanableBook, LoanableBookDTO.CollectionPage.BORROWED));
    }

    /// Updates the status of a loanable book.
    ///
    /// @param user The authenticated user.
    /// @param id The ID of the loanable book.
    /// @return `204 No Content` if the update was successful. `401 Unauthorized` if the user is not authorized to update the book.
    @PostMapping("/loans/update-status/{id}")
    public ResponseEntity<?> updateStatus(@AuthenticationPrincipal User user, @PathVariable long id) {
        if (!loanableBookService.updateLoanableBookStatus(user.getUsername(), id)) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }
        return ResponseEntity.noContent().build();
    }

    /// Deletes a loanable book.
    ///
    /// @param user The authenticated user.
    /// @param id The ID of the loanable book to remove.
    /// @return `204 No Content` if the book was removed. `401 Unauthorized` if the user is not authorized to remove the book.
    @PostMapping("/loans/delete/{id}")
    public ResponseEntity<?> deleteLoanableBook(@AuthenticationPrincipal User user, @PathVariable long id) {
        if (!loanableBookService.removeLoanableBook(user.getUsername(), id)) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }
        return ResponseEntity.noContent().build();
    }
}