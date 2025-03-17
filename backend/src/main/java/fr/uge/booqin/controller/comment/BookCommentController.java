package fr.uge.booqin.controller.comment;

import fr.uge.booqin.hibernate.entity.comment.BookComment;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.model.comment.BookCommentDTO;
import fr.uge.booqin.repository.comment.BookCommentRepository;
import fr.uge.booqin.service.comment.BookCommentService;
import lombok.AllArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;

import java.security.Principal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@AllArgsConstructor
public class BookCommentController {
    private final BookCommentService bookCommentService;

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
    public String getReplies(@PathVariable Long commentId, Model model) {
        model.addAttribute("replies", bookCommentService.getReplies(commentId));
        model.addAttribute("basePath", "books");
        return "fragments/replies :: repliesList";
    }

//    @GetMapping("/books/comments/{commentId}/replies")
//    @ResponseBody
//    public List<BookCommentDTO> getReplies(@PathVariable Long commentId, Principal principal) {
//        return bookCommentService.getReplies(commentId).stream()
//                .map(BookCommentDTO::from)
//                .collect(Collectors.toList());
//    }
}
