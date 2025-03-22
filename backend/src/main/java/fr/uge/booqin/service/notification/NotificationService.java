package fr.uge.booqin.service.notification;


import fr.uge.booqin.hibernate.entity.notification.Notification;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.repository.notification.NotificationRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service // Indique que cette classe est un service Spring
@AllArgsConstructor // Lombok : génère un constructeur avec tous les arguments
public class NotificationService {
    private final NotificationRepository notificationRepository; // Injection du repository



    // Récupère toutes les notifications d'un utilisateur, triées par date de création
    @Transactional // Lecture seule (optimisation des performances)
    public List<Notification> getNotificationsForUser(User user) {
        return notificationRepository.findByUserOrderByCreatedAtDesc(user);
    }


    @Transactional
    public List<Notification> getUnreadNotificationsForUser(User user) {
        return notificationRepository.findByUserAndReadFalseOrderByCreatedAtDesc(user);
    }

    // Marque une notification comme lue
    @Transactional
    public void markAsRead(Long notificationId) {
        notificationRepository.findById(notificationId).ifPresent(notification -> {
            notification.setRead(true); // Marque la notification comme lue
            notificationRepository.save(notification); // Sauvegarde la modification
        });
    }

    // Marque toutes les notifications d'un utilisateur comme lues
    @Transactional
    public void markAllAsRead(User user) {
        List<Notification> unreadNotifications = notificationRepository.findByUserAndReadFalseOrderByCreatedAtDesc(user); // Récupère toutes les notifications non lues
        unreadNotifications.forEach(notification -> notification.setRead(true)); // Marque chaque notification comme lue
        notificationRepository.saveAll(unreadNotifications); // Sauvegarde les modifications
    }

    @Transactional
    public void saveNotification(Notification notification) {
        System.out.println("save new notification: " );
        notificationRepository.save(notification);
    }
}
