package fr.uge.booqin.controller.vote;

import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.hibernate.entity.vote.VoteType;
import fr.uge.booqin.service.vote.BookCommentVoteService;
import lombok.AllArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Controller
@AllArgsConstructor
public class BookCommentVoteController {

    private final BookCommentVoteService voteService;

    @PostMapping("/voteBookComment/{commentId}")
    @ResponseBody
    public Map<String, Integer> vote(@PathVariable Long commentId,
                                     @RequestParam VoteType voteType,
                                     @AuthenticationPrincipal User user) {
        var result = voteService.vote(commentId, user, voteType);
        return result; // return JSON object { "upvotes": x, "downvotes": y }
    }
}