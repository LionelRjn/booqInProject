package fr.uge.booqin.model.comment;

import fr.uge.booqin.hibernate.entity.comment.BookCollectionComment;
import fr.uge.booqin.hibernate.entity.comment.BookComment;

import java.time.LocalDateTime;
import java.util.List;

public record CommentDTO(
            Long id,
            String content,
            LocalDateTime createdAt,
            String username,
            int upVotes,
            int downVotes,
            List<CommentDTO> replies
) {
    // pour BookCollectionComment
    public static CommentDTO from(BookCollectionComment comment) {
        return new CommentDTO(
                comment.getId(),
                comment.getContent(),
                comment.getCreatedAt(),
                comment.getUser().getUsername(),
                comment.getUpVotes(),
                comment.getDownVotes(),
                comment.getReplies().stream().map(CommentDTO::from).toList()
        );
    }

    // pour BookComment
    public static CommentDTO from(BookComment comment) {
        return new CommentDTO(
                comment.getId(),
                comment.getContent(),
                comment.getCreatedAt(),
                comment.getUser().getUsername(),
                comment.getUpVotes(),
                comment.getDownVotes(),
                comment.getReplies().stream().map(CommentDTO::from).toList()
        );
    }
}