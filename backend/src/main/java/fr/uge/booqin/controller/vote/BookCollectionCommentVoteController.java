package fr.uge.booqin.controller.vote;

import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.hibernate.entity.vote.VoteType;
import fr.uge.booqin.service.vote.BookCollectionCommentVoteService;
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

/// Controller handling voting operations on collection comments.
///
/// Provides endpoints for:
/// - Upvoting/downvoting collection comments
/// - Managing vote state changes
///
/// Security: All operations require authenticated users.
@Controller
@AllArgsConstructor
public class BookCollectionCommentVoteController {

    private final BookCollectionCommentVoteService voteService;

  /// Processes a vote action on a collection comment.
  ///
  /// @param commentId The ID of the comment being voted on
  /// @param voteType The type of vote (UPVOTE/DOWNVOTE)
  /// @param user The authenticated user casting the vote
  /// @return ResponseEntity containing:
  ///         - 200 OK with vote result data if successful
  ///         - 401 Unauthorized if user not authenticated
  /// @apiNote The response body includes:
  ///         - Updated vote count
  ///         - Current user's vote status
    @PostMapping("collections/voteComment/{commentId}")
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
