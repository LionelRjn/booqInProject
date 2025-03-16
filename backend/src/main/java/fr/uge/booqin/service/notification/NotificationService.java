package fr.uge.booqin.service.notification;


import fr.uge.booqin.hibernate.entity.notification.Notification;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.repository.notification.NotificationRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Set;

@AllArgsConstructor
@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public Set<Notification> findNotificationsByUser(User user) {
        Objects.requireNonNull(user);
        return notificationRepository.findAllByUser(user);
    }
}
