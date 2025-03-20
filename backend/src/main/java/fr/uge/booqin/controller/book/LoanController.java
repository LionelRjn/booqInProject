package fr.uge.booqin.controller.book;

import fr.uge.booqin.service.book.LoanableBookService;
import fr.uge.booqin.service.user.UserService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import java.security.Principal;

@Controller
@AllArgsConstructor
public class LoanController {
    private final UserService userService;
    private final LoanableBookService loanableBookService;

    @GetMapping("/my-collections/to-lend")
    public String getToLendCollection(Principal principal, Model model) {
        var user = userService.findByUsername(principal.getName())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        var toLend = loanableBookService.fetchToLendCollection(user);
        model.addAttribute("loanableBooks", toLend);
        model.addAttribute("isOwner", true);
        return "collection/collection-book-status";
    }

    @GetMapping("/my-collections/borrowed")
    public String getBorrowedCollection(Principal principal, Model model) {
        var user = userService.findByUsername(principal.getName())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        var borrowed = loanableBookService.fetchBorrowedCollection(user);
        model.addAttribute("loanableBooks", borrowed);
        model.addAttribute("isOwner", false);
        return "collection/collection-book-status";
    }

    @PostMapping("/loans/delete/{id}")
    public String deleteLoanableBook(@PathVariable long id) {
        loanableBookService.removeLoanableBook(id);
        return "redirect:/my-collections/to-lend";
    }

    @PostMapping("/loans/update-status/{id}")
    public String updateLoanableBookStatus(@PathVariable long id, HttpServletRequest request) {
        loanableBookService.updateLoanableBookStatus(id);
        // previous page
        var referer = request.getHeader("Referer");
        return "redirect:"+ referer;
    }
}
