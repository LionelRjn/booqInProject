package fr.uge.jee.hibernate.entity;
import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
public class Notification {
    public enum NotificationType {
        COMMENT_RESPONSE,
        LOAN_RESPONSE,
        BOOK_ACTIVITY,
        USER_ACTIVITY,
        COLLECTION_ACTIVITY
    }

    @Id
    @GeneratedValue
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    // TODO: Ajouter l'entité concerné par la notification (user, book, collection, etc)
    
    private NotificationType type;
    private String content;
    private LocalDateTime createdAt;

    public Notification() {

    }

    public Notification(User user, NotificationType type, String content) {
        this.user = Objects.requireNonNull(user);
        this.type = Objects.requireNonNull(type);
        this.content = Objects.requireNonNull(content);
        this.createdAt = LocalDateTime.now();
    }
}