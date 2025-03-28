package fr.uge.booqin.rest.comment;

import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.model.comment.CommentDTO;
import fr.uge.booqin.model.comment.CommentRepliesDTO;
import fr.uge.booqin.service.comment.BookCommentService;
import fr.uge.booqin.service.vote.BookCommentVoteService;
import fr.uge.booqin.utils.RoleUtils;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;

@RestController
@RequestMapping("/api/v1/books")
@AllArgsConstructor
public class BookCommentRestController {
    private final BookCommentService bookCommentService;
    private final BookCommentVoteService bookCommentVoteService;

    @PostMapping("/{bookId}/comment")
    public ResponseEntity<CommentDTO> addComment(
            @PathVariable Long bookId,
            @RequestParam String content,
            @RequestParam(required = false) Long parentCommentId,
            @AuthenticationPrincipal User user
    ) {
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        var comment = bookCommentService.addComment(bookId, content, parentCommentId, user);
        return ResponseEntity.ok(CommentDTO.from(comment));
    }

    @GetMapping("/comments/{commentId}/replies")
    public ResponseEntity<CommentRepliesDTO> getReplies(@PathVariable Long commentId, Principal principal) {
        var replies = bookCommentService.getReplies(commentId);
        var isAdmin = RoleUtils.isAdmin(principal);
        var userVoteMap = principal != null 
            ? bookCommentVoteService.getUserVotesForComments(principal.getName(), replies) 
            : null;

        var dto = CommentRepliesDTO.fromBookComments(replies, "books", isAdmin, userVoteMap);
        return ResponseEntity.ok(dto);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/admin/remove-comment/{bookId}/{commentId}")
    public ResponseEntity<Void> removeComment(@PathVariable Long bookId, @PathVariable Long commentId) {
        if (!bookCommentService.removeComment(commentId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Comment not found");
        }
        return ResponseEntity.ok().build();
    }
}