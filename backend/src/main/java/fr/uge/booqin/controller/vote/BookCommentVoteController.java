package fr.uge.booqin.controller.vote;

import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.hibernate.entity.vote.VoteType;
import fr.uge.booqin.service.vote.BookCommentVoteService;
import fr.uge.booqin.service.vote.VoteResult;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.Map;

/// Controller handling voting operations on book comments.
///
/// Provides endpoints for:
/// - Upvoting/downvoting book comments
/// - Tracking user vote status
/// - Calculating comment vote totals
///
/// Security: All operations require authenticated users.
@Controller
@AllArgsConstructor
public class BookCommentVoteController {

    private final BookCommentVoteService voteService;

    /// Processes a vote action on a book comment.
    ///
    /// @param commentId The ID of the comment being voted on (path variable)
    /// @param voteType The type of vote (UPVOTE/DOWNVOTE) (request parameter)
    /// @param user The authenticated user casting the vote (injected)
    /// @return ResponseEntity containing:
    ///         - HTTP 200 OK with vote result data if successful, including:
    ///           * updated vote count
    ///           * current user's vote status
    ///           * comment ID
    ///         - HTTP 401 Unauthorized if user not authenticated
    @PostMapping("books/voteComment/{commentId}")
    @ResponseBody
    public ResponseEntity<VoteResult> vote(@PathVariable Long commentId,
                                           @RequestParam VoteType voteType,
                                           @AuthenticationPrincipal User user) {
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        var result = voteService.vote(commentId, user, voteType);
        return ResponseEntity.ok(result);
    }
}