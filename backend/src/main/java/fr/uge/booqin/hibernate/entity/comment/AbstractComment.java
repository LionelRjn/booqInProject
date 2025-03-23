package fr.uge.booqin.hibernate.entity.comment;

import fr.uge.booqin.hibernate.entity.user.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Objects;

@MappedSuperclass
@Getter
@Setter
abstract class AbstractComment {
    @Id
    @GeneratedValue
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;
    private String content;
    private LocalDateTime createdAt;

    @Version
    private Long version;

    AbstractComment() {

    }

    AbstractComment(User user, String content) {
        this.user = Objects.requireNonNull(user);
        this.content = Objects.requireNonNull(content);
        this.createdAt = LocalDateTime.now();
    }
}