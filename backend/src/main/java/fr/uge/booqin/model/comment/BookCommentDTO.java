package fr.uge.booqin.model.comment;

import fr.uge.booqin.hibernate.entity.comment.BookComment;

import java.util.List;

public record BookCommentDTO(Long id, String content, String username, List<BookComment> replies) {
    public static BookCommentDTO from(BookComment bookComment) {
        return new BookCommentDTO(bookComment.getId(), bookComment.getContent(), bookComment.getUser().getUsername(), bookComment.getReplies());
    }
}