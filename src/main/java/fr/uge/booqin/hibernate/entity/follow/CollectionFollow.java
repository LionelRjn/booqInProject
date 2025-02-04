package fr.uge.booqin.hibernate.entity.follow;

import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.hibernate.entity.CompositeKeyUser;
import fr.uge.booqin.hibernate.entity.user.User;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "collection_follows")
@IdClass(CompositeKeyUser.class)
@Getter
@Setter
@NoArgsConstructor
public class CollectionFollow {
    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    private User user; // follower

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    private BookCollection entity; // collection

    private LocalDateTime followedAt;

    public CollectionFollow(User user, BookCollection collection) {
        this.user = user;
        this.entity = collection;
        this.followedAt = LocalDateTime.now();
    }
}
