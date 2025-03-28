package fr.uge.booqin.rest.book;

import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.service.book.WaitingListService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
@AllArgsConstructor
public class WaitingListRestController {
    private final WaitingListService waitingListService;

    @PostMapping("/books/notify/toggle/{id}")
    public ResponseEntity<?> registerWaitingList(@PathVariable("id") long bookId, @AuthenticationPrincipal User user) {
        var toggle = waitingListService.toggleWaitingList(bookId, user.getUsername());
        return ResponseEntity.ok(toggle);
    }
}
