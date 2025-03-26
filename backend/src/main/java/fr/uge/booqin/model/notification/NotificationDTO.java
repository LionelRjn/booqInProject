package fr.uge.booqin.model.notification;

import fr.uge.booqin.hibernate.entity.notification.Notification;
import fr.uge.booqin.hibernate.entity.notification.Notification.NotificationType;
import fr.uge.booqin.hibernate.entity.notification.Notification.ResourceType;
import java.time.LocalDateTime;

public record NotificationDTO(
        Long id,
        String username,
        Long resourceId,
        String content,
        LocalDateTime createdAt,
        boolean read
) {
    public static NotificationDTO from(Notification notification) {
        return new NotificationDTO(
                notification.getId(),
                notification.getUser().getUsername(),
                notification.getResourceId(),
                notification.getContent(),
                notification.getCreatedAt(),
                notification.isRead()
        );
    }
}
