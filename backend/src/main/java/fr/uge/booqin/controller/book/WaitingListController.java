package fr.uge.booqin.controller.book;

import fr.uge.booqin.service.book.WaitingListService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import java.security.Principal;

@Controller
@AllArgsConstructor
public class WaitingListController {
    private final WaitingListService waitingListService;

    @PostMapping("/books/waiting/register/{id}")
    public String registerWaitingList(@PathVariable("id") long bookId, Principal principal) {
        waitingListService.registerWaitingList(bookId, principal.getName());
        return "redirect:/books/" + bookId;
    }

    @PostMapping("/books/waiting/unregister/{id}")
    public String unregisterWaitingList(@PathVariable("id") long bookId, Principal principal) {
        waitingListService.unregisterWaitingList(bookId, principal.getName());
        return "redirect:/books/" + bookId;
    }
}
