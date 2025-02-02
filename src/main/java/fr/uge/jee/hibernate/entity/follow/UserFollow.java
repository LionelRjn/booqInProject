package fr.uge.jee.hibernate.entity.follow;

import fr.uge.jee.hibernate.entity.BookCollection;
import fr.uge.jee.hibernate.entity.CompositeKeyUser;
import fr.uge.jee.hibernate.entity.User;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_follows")
@IdClass(CompositeKeyUser.class)
public class UserFollow {
    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    private User user; // follower

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    private User entity; // followed

    private LocalDateTime followedAt;

    public UserFollow() {

    }

    public UserFollow(User follower, User followed) {
        this.user = follower;
        this.entity = followed;
        this.followedAt = LocalDateTime.now();
    }
}
