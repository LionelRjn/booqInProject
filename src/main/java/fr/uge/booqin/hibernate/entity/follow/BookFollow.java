package fr.uge.booqin.hibernate.entity.follow;

import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.CompositeKeyUser;
import fr.uge.booqin.hibernate.entity.user.User;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "book_follows")
@IdClass(CompositeKeyUser.class)
@Getter
@Setter
@NoArgsConstructor
public class BookFollow {
    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "follower_id")
    private User user;

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id")
    private Book entity;

    private LocalDateTime followedAt;

    public BookFollow(User user, Book book) {
        this.user = user;
        this.entity = book;
        this.followedAt = LocalDateTime.now();
    }
}
