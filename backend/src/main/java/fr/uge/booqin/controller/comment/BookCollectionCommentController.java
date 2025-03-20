package fr.uge.booqin.controller.comment;

import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.service.comment.BookCollectionCommentService;
import fr.uge.booqin.service.vote.BookCollectionCommentVoteService;
import fr.uge.booqin.utils.AdminUtils;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;

@Controller
@AllArgsConstructor
public class BookCollectionCommentController {
    private final BookCollectionCommentService bookCollectionCommentService;
    private final BookCollectionCommentVoteService bookCollectionCommentVoteService;

    @PostMapping("/collections/{collectionId}/comment")
    public String addComment(
            @PathVariable Long collectionId,
            @RequestParam String content,
            @RequestParam(required = false) Long parentCommentId,
            @AuthenticationPrincipal User user
    ) {
        if (user == null){
            return "redirect:/login";
        }
        bookCollectionCommentService.addComment(collectionId, content, parentCommentId, user);
        return "redirect:/collection/" + collectionId;
    }


    @GetMapping("/collections/comments/{commentId}/replies")
    public String getReplies(@PathVariable Long commentId, Model model, Principal principal) {
        var replies = bookCollectionCommentService.getReplies(commentId);
        model.addAttribute("replies", replies);
        model.addAttribute("basePath", "collections");
        model.addAttribute("isAdmin", AdminUtils.isAdmin(principal));

        if (principal != null) {
            model.addAttribute("userVoteMap", bookCollectionCommentVoteService.getUserVotesForComments(principal.getName(), replies));
        } else {
            model.addAttribute("userVoteMap", null);
        }
        return "fragments/replies :: repliesList";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/collections/admin/remove-comment/{collectionId}/{commentId}")
    public String removeComment(@PathVariable Long collectionId, @PathVariable Long commentId, Model model) {
        if (!bookCollectionCommentService.removeComment(commentId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Comment not found");
        }
        return "redirect:/collection/" + collectionId;
    }
}
