package fr.uge.jee.hibernate.entity.vote;

import fr.uge.jee.hibernate.entity.user.User;
import fr.uge.jee.hibernate.entity.CompositeKeyUser;
import fr.uge.jee.hibernate.entity.comment.BookComment;

import javax.persistence.*;
import java.util.Objects;

@Entity
@IdClass(CompositeKeyUser.class)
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

    public BookCommentVote() {

    }

    public BookCommentVote(User user, BookComment comment, VoteType type) {
        this.user = Objects.requireNonNull(user);
        this.entity = Objects.requireNonNull(comment);
        this.voteType = Objects.requireNonNull(type);
    }

}
