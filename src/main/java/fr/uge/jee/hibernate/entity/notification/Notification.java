package fr.uge.jee.hibernate.entity.notification;
import fr.uge.jee.hibernate.entity.user.User;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "Notifications")
public class Notification {
    public enum NotificationType {
        COMMENT_RESPONSE,
        LOAN_RESPONSE,
        BOOK_ACTIVITY,
        USER_ACTIVITY,
        COLLECTION_ACTIVITY
    }

    public enum ResourceType {
        BOOK,
        COLLECTION,
        USER,
        COMMENT
    }

    @Id
    @GeneratedValue
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    private Long resourceId;
    private ResourceType resourceType;
    private NotificationType type;
    private String content;
    private LocalDateTime createdAt;

    public Notification() {

    }

    public Notification(User user, Long resourceId, ResourceType resourceType,  NotificationType type, String content) {
        this.user = Objects.requireNonNull(user);
        this.resourceId = Objects.requireNonNull(resourceId);
        this.resourceType = Objects.requireNonNull(resourceType);
        this.type = Objects.requireNonNull(type);
        this.content = Objects.requireNonNull(content);
        this.createdAt = LocalDateTime.now();
    }
}