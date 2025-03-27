package fr.uge.booqin.rest.vote;

import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.hibernate.entity.vote.VoteType;
import fr.uge.booqin.service.vote.BookCollectionCommentVoteService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@AllArgsConstructor
public class BookCollectionCommentVoteRestController {

    private final BookCollectionCommentVoteService voteService;

    @PostMapping("/collections/voteComment/{commentId}")
    public ResponseEntity<Map<String, Object>> vote(
            @PathVariable Long commentId,
            @RequestParam VoteType voteType,
            @AuthenticationPrincipal User user) {
        
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        
        var result = voteService.vote(commentId, user, voteType);
        return ResponseEntity.ok(result);
    }
}