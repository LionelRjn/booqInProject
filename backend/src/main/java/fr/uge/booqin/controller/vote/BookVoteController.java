package fr.uge.booqin.controller.vote;

import fr.uge.booqin.hibernate.entity.vote.BookVote;
import fr.uge.booqin.hibernate.entity.vote.VoteType;
import fr.uge.booqin.service.vote.BookVoteService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;

@AllArgsConstructor
@Controller
public class BookVoteController {

    private final BookVoteService bookVoteService;

    @PostMapping("voteBook/{bookId}/{voteType}")
    public String voteBookProcess(@PathVariable Long bookId, @PathVariable VoteType voteType, Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }
        try{
            bookVoteService.createOrUpdateVote(principal.getName(), bookId, voteType);
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
        return "redirect:/books/" + bookId;
    }

}
