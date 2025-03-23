package fr.uge.booqin.controller.book;

import fr.uge.booqin.service.book.LoanableBookService;
import fr.uge.booqin.service.user.UserService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

/// Controller for managing loanable books
///
/// ## Endpoints
///
/// - `GET /my-collections/to-lend`
/// - `GET /my-collections/borrowed`
/// - `POST /loans/delete/{id}`
/// - `POST /loans/update-status/{id}`
@Controller
@AllArgsConstructor
public class LoanController {
    private final UserService userService;
    private final LoanableBookService loanableBookService;

    /// Retrieves the list of books available for lending by the authenticated user.
    ///
    /// @param principal The authenticated user.
    /// @param model The model used for rendering the view.
    /// @return The `"collection/collection-book-status"` view.
    @GetMapping("/my-collections/to-lend")
    public String getToLendCollection(
            Principal principal,
            Model model,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            RedirectAttributes redirectAttributes) {
        var user = userService.findByUsername(principal.getName())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        var validatedSize = Math.max(10, Math.min(size, 20));
        var validatedPage = Math.max(0, page);
        var loanableBooksPage = loanableBookService.fetchToLendCollection(user, validatedPage, validatedSize);

        var totalPages = loanableBooksPage.getTotalPages();
        if (validatedPage >= totalPages && totalPages > 0) {
            redirectAttributes.addAttribute("page", totalPages - 1);
            redirectAttributes.addAttribute("size", validatedSize);
            return "redirect:/my-collections/to-lend";
        }
        model.addAttribute("loanableBooksPage", loanableBooksPage);
        model.addAttribute("isOwner", true);
        return "collection/collection-book-status";
    }

    /// Retrieves the list of books currently borrowed by the authenticated user.
    ///
    /// @param principal The authenticated user.
    /// @param model The model used for rendering the view.
    /// @return The `"collection/collection-book-status"` view.
    @GetMapping("/my-collections/borrowed")
    public String getBorrowedCollection(
            Principal principal,
            Model model,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            RedirectAttributes redirectAttributes) {
        var user = userService.findByUsername(principal.getName())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        var validatedSize = Math.max(10, Math.min(size, 20));
        var validatedPage = Math.max(0, page);
        var loanableBooksPage = loanableBookService.fetchBorrowedCollection(user, validatedPage, validatedSize);

        var totalPages = loanableBooksPage.getTotalPages();
        if (validatedPage >= totalPages && totalPages > 0) {
            redirectAttributes.addAttribute("page", totalPages - 1);
            redirectAttributes.addAttribute("size", validatedSize);
            return "redirect:/my-collections/borrowed";
        }
        model.addAttribute("loanableBooksPage", loanableBooksPage);
        model.addAttribute("isOwner", false);
        return "collection/collection-book-status";
    }

    /// Deletes a loanable book if the authenticated user is the owner.
    ///
    /// @param id The ID of the book to delete.
    /// @param principal The authenticated user.
    /// @return A redirect to `"my-collections/to-lend"`.
    /// @throws ResponseStatusException If the user is not the owner.
    @PostMapping("/loans/delete/{id}")
    public String deleteLoanableBook(@PathVariable long id, Principal principal) {
        if (!loanableBookService.removeLoanableBook(principal.getName(), id)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return "redirect:/my-collections/to-lend";
    }

    /// Updates the status of a loanable book.
    ///
    /// @param id The ID of the loanable book.
    /// @param principal The authenticated user.
    /// @param request The HTTP request used to retrieve the previous page.
    /// @return A redirect to the previous page (`Referer` header).
    /// @throws ResponseStatusException If the user is not authorized to update the book's status.
    @PostMapping("/loans/update-status/{id}")
    public String updateLoanableBookStatus(@PathVariable long id, Principal principal, HttpServletRequest request) {
        if (!loanableBookService.updateLoanableBookStatus(principal.getName(), id)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        // previous page
        var referer = request.getHeader("Referer");
        return "redirect:"+ referer;
    }
}
