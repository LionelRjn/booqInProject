package fr.uge.booqin.hibernate.entity.notification;

import fr.uge.booqin.hibernate.entity.user.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "Notifications")
@Getter
@Setter
@NoArgsConstructor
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
    private boolean read;

    public Notification(User user, Long resourceId, ResourceType resourceType,  NotificationType type, String content) {
        this.user = Objects.requireNonNull(user);
        this.resourceId = resourceId;
        this.resourceType = resourceType;
        this.type = Objects.requireNonNull(type);
        this.content = Objects.requireNonNull(content);
        this.createdAt = LocalDateTime.now();
    }

    @Override
    public String toString() {
        return "Notification{" +
                "id=" + id +
                ", username=" + (user != null ? user.getUsername() : null) +
                ", resourceId=" + resourceId +
                ", resourceType=" + resourceType +
                ", type=" + type +
                ", content='" + content + '\'' +
                ", createdAt=" + createdAt +
                ", read=" + read +
                '}';
    }
}