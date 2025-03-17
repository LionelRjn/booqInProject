package fr.uge.booqin.controller.comment;

import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.service.comment.BookCollectionCommentService;
import lombok.AllArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@AllArgsConstructor
public class BookCollectionCommentController {
    private final BookCollectionCommentService bookCollectionCommentService;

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
    public String getReplies(@PathVariable Long commentId, Model model) {
        model.addAttribute("replies", bookCollectionCommentService.getReplies(commentId));
        model.addAttribute("basePath", "collections");
        return "fragments/replies :: repliesList";
    }
}
