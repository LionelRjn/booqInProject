package fr.uge.booqin.hibernate.entity.follow;

import fr.uge.booqin.hibernate.entity.CompositeKeyUser;
import fr.uge.booqin.hibernate.entity.user.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "user_follows")
@IdClass(CompositeKeyUser.class)
@Getter
@Setter
@NoArgsConstructor
public class UserFollow {
    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "follower_id")
    private User user;

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "followed_id")
    private User entity;

    private LocalDateTime followedAt;

    public UserFollow(User follower, User followed) {
        this.user = follower;
        this.entity = followed;
        this.followedAt = LocalDateTime.now();
    }


}
