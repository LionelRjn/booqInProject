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

/// Controller handling voting operations on book collections.
///
/// Manages upvoting and downvoting of book collections,
/// with proper authentication and validation checks.
@AllArgsConstructor
@Controller
public class BookCollectionVoteController {
    private final BookCollectionVoteService bookCollectionVoteService;

    /// Processes a vote action on a book collection.
    ///
    /// @param collectionId ID of the collection being voted on
    /// @param voteType Type of vote (UPVOTE/DOWNVOTE)
    /// @param principal Authenticated user making the vote
    /// @return String redirect path:
    ///         - Collection details page on success
    ///         - Login page if unauthenticated
    /// @throws ResponseStatusException HTTP 404 if:
    ///         - Collection doesn't exist
    ///         - Vote operation fails validation
    @PostMapping("voteCollection/{collectionId}/{voteType}")
    public String voteCollectionProcess(@PathVariable Long collectionId, @PathVariable VoteType voteType, Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }
        try{
            bookCollectionVoteService.vote(principal.getName(), collectionId, voteType);
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
        return "redirect:/collection/" + collectionId;
    }
}
