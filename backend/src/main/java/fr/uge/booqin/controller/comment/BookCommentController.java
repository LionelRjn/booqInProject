package fr.uge.booqin.controller.comment;

import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.service.comment.BookCommentService;
import fr.uge.booqin.service.vote.BookCommentVoteService;
import lombok.AllArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;

import java.security.Principal;

@Controller
@AllArgsConstructor
public class BookCommentController {
    private final BookCommentService bookCommentService;
    private final BookCommentVoteService bookCommentVoteService;

    @PostMapping("/books/{bookId}/comment")
    public String addComment(
            @PathVariable Long bookId,
            @RequestParam String content,
            @RequestParam(required = false) Long parentCommentId,
            @AuthenticationPrincipal User user
    ) {
        if (user == null){
            return "redirect:/login";
        }
        bookCommentService.addComment(bookId, content, parentCommentId, user);
        return "redirect:/books/" + bookId;
    }


    @GetMapping("/books/comments/{commentId}/replies")
    public String getReplies(@PathVariable Long commentId, Model model, Principal principal) {
        var replies = bookCommentService.getReplies(commentId);
        model.addAttribute("replies", replies);
        model.addAttribute("basePath", "books");

        if (principal != null) {
            model.addAttribute("userVoteMap", bookCommentVoteService.getUserVotesForComments(principal.getName(), replies));
        } else {
            model.addAttribute("userVoteMap", null);
        }
        return "fragments/replies :: repliesList";
    }
}
