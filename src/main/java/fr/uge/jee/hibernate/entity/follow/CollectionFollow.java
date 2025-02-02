package fr.uge.jee.hibernate.entity.follow;

import fr.uge.jee.hibernate.entity.collection.BookCollection;
import fr.uge.jee.hibernate.entity.CompositeKeyUser;
import fr.uge.jee.hibernate.entity.user.User;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "collection_follows")
@IdClass(CompositeKeyUser.class)
public class CollectionFollow {
    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    private User user; // follower

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    private BookCollection entity; // collection

    private LocalDateTime followedAt;

    public CollectionFollow() {

    }

    public CollectionFollow(User user, BookCollection collection) {
        this.user = user;
        this.entity = collection;
        this.followedAt = LocalDateTime.now();
    }
}
