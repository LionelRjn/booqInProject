package fr.uge.booqin.model.comment;

import fr.uge.booqin.hibernate.entity.comment.BookCollectionComment;
import fr.uge.booqin.hibernate.entity.comment.BookComment;
import fr.uge.booqin.hibernate.entity.vote.VoteType;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public record CommentDTO(
            Long id,
            String content,
            LocalDateTime createdAt,
            String username,
            int upVotes,
            int downVotes,
            int repliesCount,
            boolean isDeletable,
            VoteType userVote
) {
    // pour BookCollectionComment
    public static CommentDTO from(BookCollectionComment comment, boolean isAdmin, VoteType userVote) {
        return new CommentDTO(
                comment.getId(),
                comment.getContent(),
                comment.getCreatedAt(),
                comment.getUser().getUsername(),
                comment.getUpVotes(),
                comment.getDownVotes(),
                comment.getReplies().size(),
                isAdmin ? true : false,
                userVote
        );
    }

    // pour BookComment
    public static CommentDTO from(BookComment comment, boolean isAdmin, VoteType userVote) {
        return new CommentDTO(
                comment.getId(),
                comment.getContent(),
                comment.getCreatedAt(),
                comment.getUser().getUsername(),
                comment.getUpVotes(),
                comment.getDownVotes(),
                comment.getReplies().size(),
                isAdmin ? true : false,
                userVote
        );
    }
}