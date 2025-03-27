package fr.uge.booqin.hibernate.entity.vote;

import fr.uge.booqin.hibernate.entity.CompositeKeyUser;
import fr.uge.booqin.hibernate.entity.book.Book;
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

    @Version
    private Long version;

    public BookVote(User user, Book book, VoteType type) {
        this.user = user;
        this.entity = book;
        this.voteType = Objects.requireNonNull(type);
    }
}
