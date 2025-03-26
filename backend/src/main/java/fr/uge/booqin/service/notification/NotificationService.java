package fr.uge.booqin.service.notification;


import fr.uge.booqin.hibernate.entity.notification.Notification;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.repository.notification.NotificationRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service // Indique que cette classe est un service Spring
@AllArgsConstructor // Lombok : génère un constructeur avec tous les arguments
public class NotificationService {
    private final NotificationRepository notificationRepository; // Injection du repository



    // Récupère toutes les notifications d'un utilisateur, triées par date de création
    @Transactional // Lecture seule (optimisation des performances)
    public List<Notification> getNotificationsForUser(User user) {
        var notifs =  notificationRepository.findByUserOrderByCreatedAtDesc(user);
        System.out.println("notification pour le user " + user.getUsername() + " :" + notifs.stream().map(Notification::getContent).collect(Collectors.joining(" ,")));
        return notifs;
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


    @Transactional
    public void deleteNotification(Long id) {
        notificationRepository.deleteById(id);
    }

    @Transactional
    public void deleteAllNotificationsForUser(User user) {
        List<Notification> userNotifications = notificationRepository.findByUserOrderByCreatedAtDesc(user);
        notificationRepository.deleteAll(userNotifications);
    }
}
