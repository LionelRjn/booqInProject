package fr.uge.booqin.rest.vote;

import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.hibernate.entity.vote.VoteType;
import fr.uge.booqin.model.vote.VoteResponseDTO;
import fr.uge.booqin.service.vote.BookCommentVoteService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@AllArgsConstructor
public class BookCommentVoteRestController {

    private final BookCommentVoteService voteService;

    @PostMapping("/books/vote-comment/{commentId}")
    public ResponseEntity<VoteResponseDTO> vote(
            @PathVariable Long commentId,
            @RequestParam VoteType voteType,
            @AuthenticationPrincipal User user) {
        
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        
        var voteResult = voteService.vote(commentId, user, voteType);
        return ResponseEntity.ok(new VoteResponseDTO(voteResult.upVotes(), voteResult.downVotes(), voteResult.userVote()));
    }
}