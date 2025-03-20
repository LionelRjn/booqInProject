package fr.uge.booqin.controller.vote;

import fr.uge.booqin.hibernate.entity.vote.VoteType;
import fr.uge.booqin.service.vote.BookCollectionVoteService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;

@AllArgsConstructor
@Controller
public class BookCollectionVoteController {
    private final BookCollectionVoteService bookCollectionVoteService;

    @PostMapping("voteCollection/{collectionId}/{voteType}")
    public String voteCollectionProcess(@PathVariable Long collectionId, @PathVariable VoteType voteType, Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }
        try{
            bookCollectionVoteService.createOrUpdateVote(principal.getName(), collectionId, voteType);
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
        return "redirect:/collection/" + collectionId;
    }
}
