package fr.uge.booqin.model.comment;

import fr.uge.booqin.hibernate.entity.comment.BookCollectionComment;
import fr.uge.booqin.hibernate.entity.comment.BookComment;
import fr.uge.booqin.hibernate.entity.vote.VoteType;

import java.util.List;
import java.util.Map;

public record CommentRepliesDTO(
            List<CommentDTO> replies,
            String basePath
) {
    // pour BookCollectionComment
    public static CommentRepliesDTO fromCollectionComments(
            List<BookCollectionComment> comments,
            String basePath,
            boolean isAdmin,
            VoteType userVote) {
        return new CommentRepliesDTO(
                comments.stream().map(c -> CommentDTO.from(c, isAdmin, userVote)).toList(),
                basePath
        );
    }

    // pour BookComment
    public static CommentRepliesDTO fromBookComments(
            List<BookComment> comments,
            String basePath,
            boolean isAdmin,
            VoteType userVote) {
        return new CommentRepliesDTO(
                comments.stream().map(c -> CommentDTO.from(c, isAdmin, userVote)).toList(),
                basePath
        );
    }
}