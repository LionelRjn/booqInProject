package fr.uge.booqin.hibernate.entity.vote;

import fr.uge.booqin.hibernate.entity.CompositeKeyUser;
import fr.uge.booqin.hibernate.entity.comment.BookComment;
import fr.uge.booqin.hibernate.entity.user.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Objects;

@Entity
@IdClass(CompositeKeyUser.class)
@Getter
@Setter
@NoArgsConstructor
public class BookCommentVote {

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;
    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "comment_id")
    private BookComment entity;

    private VoteType voteType;

    @Version
    private Long version;

    public BookCommentVote(User user, BookComment comment, VoteType type) {
        this.user = Objects.requireNonNull(user);
        this.entity = Objects.requireNonNull(comment);
        this.voteType = Objects.requireNonNull(type);
    }

}
