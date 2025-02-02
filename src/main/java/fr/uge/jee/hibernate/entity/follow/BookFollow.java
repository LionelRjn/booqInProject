package fr.uge.jee.hibernate.entity.follow;

import fr.uge.jee.hibernate.entity.book.Book;
import fr.uge.jee.hibernate.entity.CompositeKeyUser;
import fr.uge.jee.hibernate.entity.user.User;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "book_follows")
@IdClass(CompositeKeyUser.class)
public class BookFollow {
    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    private User user; // follower

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id")
    private Book entity;

    private LocalDateTime followedAt;

    public BookFollow() {

    }

    public BookFollow(User user, Book book) {
        this.user = user;
        this.entity = book;
        this.followedAt = LocalDateTime.now();
    }
}
