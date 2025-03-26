package fr.uge.booqin.rest.book;

import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.model.book.LoanableBookDTO;
import fr.uge.booqin.model.book.PageDTO;
import fr.uge.booqin.service.book.LoanableBookService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1")
public class LoanRestController {
    private final LoanableBookService loanableBookService;

    @GetMapping("/my-collections/to-lend")
    public PageDTO<LoanableBookDTO> getToLendCollection(
            @AuthenticationPrincipal User user,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        var books = loanableBookService.fetchToLendCollection(user, page, size);
        return PageDTO.from(books, loanableBook -> LoanableBookDTO.fromEntity(user, loanableBook, LoanableBookDTO.CollectionPage.TO_LEND));
    }

    @GetMapping("/my-collections/borrowed")
    public PageDTO<LoanableBookDTO> getBorrowedCollection(
            @AuthenticationPrincipal User user,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        var books = loanableBookService.fetchBorrowedCollection(user, page, size);
        return PageDTO.from(books, loanableBook -> LoanableBookDTO.fromEntity(loanableBook.getOwner(), loanableBook, LoanableBookDTO.CollectionPage.BORROWED));
    }

    @PostMapping("/loans/update-status/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateStatus(@AuthenticationPrincipal User user, @PathVariable long id) {
        if (!loanableBookService.updateLoanableBookStatus(user.getUsername(), id)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
    }

    @PostMapping("/loans/delete/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteLoanableBook(@AuthenticationPrincipal User user, @PathVariable long id) {
        if (!loanableBookService.removeLoanableBook(user.getUsername(), id)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
    }
}