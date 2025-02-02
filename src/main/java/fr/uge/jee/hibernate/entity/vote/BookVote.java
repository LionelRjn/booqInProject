package fr.uge.jee.hibernate.entity.vote;

import fr.uge.jee.hibernate.entity.book.Book;
import fr.uge.jee.hibernate.entity.user.User;
import fr.uge.jee.hibernate.entity.CompositeKeyUser;

import javax.persistence.*;
import java.util.Objects;

@Entity
@IdClass(CompositeKeyUser.class)
public class BookVote {
    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;
    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id")
    private Book entity;

    private VoteType voteType;

    public BookVote() {

    }

    public BookVote(User user, Book book, VoteType type) {
        this.user = user;
        this.entity = book;
        this.voteType = Objects.requireNonNull(type);
    }
}
