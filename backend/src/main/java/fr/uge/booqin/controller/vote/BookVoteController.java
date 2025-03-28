package fr.uge.booqin.controller.vote;

import fr.uge.booqin.hibernate.entity.vote.VoteType;
import fr.uge.booqin.service.vote.BookVoteService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;

/// Controller handling voting operations on books.
///
/// Manages upvoting and downvoting of individual books,
/// with proper authentication and validation checks.
///
/// Voting affects book popularity rankings and user recommendations.
@AllArgsConstructor
@Controller
public class BookVoteController {

    private final BookVoteService bookVoteService;

    /// Processes a vote action on a book.
    ///
    /// @param bookId ID of the book being voted on (required)
    /// @param voteType Type of vote: UPVOTE or DOWNVOTE (required)
    /// @param principal Currently authenticated user (nullable)
    /// @return Redirect path:
    ///         - Book details page ("/books/{bookId}") on success
    ///         - Login page if user not authenticated
    /// @throws ResponseStatusException HTTP 404 if:
    ///         - Book doesn't exist
    ///         - User cannot vote (already voted same way)
    ///         - Other validation errors occur
    @PostMapping("voteBook/{bookId}/{voteType}")
    public String voteBookProcess(@PathVariable Long bookId, @PathVariable VoteType voteType, Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }
        try{
            bookVoteService.vote(principal.getName(), bookId, voteType);
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
        return "redirect:/books/" + bookId;
    }

}
