package fr.uge.booqin.controller.comment;

import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.service.comment.BookCommentService;
import fr.uge.booqin.service.vote.BookCommentVoteService;
import fr.uge.booqin.utils.RoleUtils;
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

/// Controller handling comment operations for books.
///
/// Manages creation, retrieval, and moderation of comments
/// and their replies on individual book pages.
/// Provides endpoints for:
/// - Adding new comments and replies
/// - Viewing comment threads
/// - Admin comment moderation
@Controller
@AllArgsConstructor
public class BookCommentController {
    private final BookCommentService bookCommentService;
    private final BookCommentVoteService bookCommentVoteService;


    /// Adds a new comment or reply to a book's discussion.
    ///
    /// @param bookId The ID of the book being commented on
    /// @param content The text content of the comment
    /// @param parentCommentId The parent comment ID for replies (optional)
    /// @param user The authenticated user making the comment
    /// @return Redirect to the book's page
    /// @throws ResponseStatusException Implicit 302 redirect to login if unauthenticated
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

    /// Retrieves all replies for a specific comment.
    ///
    /// @param commentId The parent comment ID to fetch replies for
    /// @param model The view model to populate with data
    /// @param principal The currently authenticated user (optional)
    /// @return Thymeleaf fragment template "repliesList"
    @GetMapping("/books/comments/{commentId}/replies")
    public String getReplies(@PathVariable Long commentId, Model model, Principal principal) {
        var replies = bookCommentService.getReplies(commentId);
        model.addAttribute("replies", replies);
        model.addAttribute("basePath", "books");
        model.addAttribute("isAdmin", RoleUtils.isAdmin(principal));

        if (principal != null) {
            model.addAttribute("userVoteMap", bookCommentVoteService.getUserVotesForComments(principal.getName(), replies));
        } else {
            model.addAttribute("userVoteMap", null);
        }
        return "fragments/replies :: repliesList";
    }


    /// Admin-only endpoint to remove inappropriate comments.
    ///
    /// @param bookId The book ID for redirect purposes
    /// @param commentId The comment ID to remove
    /// @param model The view model
    /// @return Redirect to the book's page
    /// @throws ResponseStatusException HTTP 404 if comment not found
    /// @throws ResponseStatusException HTTP 403 if unauthorized (non-admin)
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/books/admin/remove-comment/{bookId}/{commentId}")
    public String removeComment(@PathVariable Long bookId, @PathVariable Long commentId, Model model) {
        if (!bookCommentService.removeComment(commentId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Comment not found");
        }
        return "redirect:/books/" + bookId;
    }
}
