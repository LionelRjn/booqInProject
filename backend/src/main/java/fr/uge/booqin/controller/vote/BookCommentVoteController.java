package fr.uge.booqin.controller.vote;

import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.hibernate.entity.vote.VoteType;
import fr.uge.booqin.service.vote.BookCommentVoteService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Controller
@AllArgsConstructor
public class BookCommentVoteController {

    private final BookCommentVoteService voteService;

    @PostMapping("books/voteComment/{commentId}")
    @ResponseBody
    public ResponseEntity<Map<String, Integer>> vote(@PathVariable Long commentId,
                                                     @RequestParam VoteType voteType,
                                                     @AuthenticationPrincipal User user) {
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build(); // envoie un code d'erreur 401
        }
        var result = voteService.vote(commentId, user, voteType);
        return ResponseEntity.ok(result); // return JSON object { "upvotes": x, "downvotes": y }
    }
}