package fr.uge.booqin.rest.comment;

import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.model.comment.CommentDTO;
import fr.uge.booqin.model.comment.CommentRepliesDTO;
import fr.uge.booqin.service.comment.BookCollectionCommentService;
import fr.uge.booqin.service.vote.BookCollectionCommentVoteService;
import fr.uge.booqin.utils.RoleUtils;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;

@RestController
@RequestMapping("/api/v1/collections")
@AllArgsConstructor
public class BookCollectionCommentRestController {
    private final BookCollectionCommentService bookCollectionCommentService;
    private final BookCollectionCommentVoteService bookCollectionCommentVoteService;

    public record AddCommentRequest(@NotBlank String content, Long parentCommentId){}

    @PostMapping("/{collectionId}/comment")
    public ResponseEntity<CommentDTO> addComment(
            @PathVariable Long collectionId,
            @Valid @RequestBody AddCommentRequest commentRequest,
            @AuthenticationPrincipal User user
    ) {
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        var comment = bookCollectionCommentService.addComment(collectionId, commentRequest.content, commentRequest.parentCommentId, user);
        return ResponseEntity.ok(CommentDTO.from(comment));
    }

    @GetMapping("/comments/{commentId}/replies")
    public ResponseEntity<CommentRepliesDTO> getReplies(@PathVariable Long commentId, Principal principal) {
        System.out.println("GET REPLIES CALLED");
        var replies = bookCollectionCommentService.getReplies(commentId);
        var isAdmin = RoleUtils.isAdmin(principal);
        var userVoteMap = principal != null 
            ? bookCollectionCommentVoteService.getUserVotesForComments(principal.getName(), replies) 
            : null;

        var dto = CommentRepliesDTO.fromCollectionComments(replies, "collections", isAdmin, userVoteMap);
        System.out.println("Returns : " + dto);
        return ResponseEntity.ok(dto);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/admin/remove-comment/{collectionId}/{commentId}")
    public ResponseEntity<Void> removeComment(@PathVariable Long collectionId, @PathVariable Long commentId) {
        if (!bookCollectionCommentService.removeComment(commentId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Comment not found");
        }
        return ResponseEntity.ok().build();
    }
}