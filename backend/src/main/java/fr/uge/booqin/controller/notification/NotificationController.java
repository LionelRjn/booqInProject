package fr.uge.booqin.controller.notification;


import fr.uge.booqin.hibernate.entity.notification.Notification;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.service.notification.NotificationService;
import lombok.AllArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController // Base URL pour les endpoints de notifications
@AllArgsConstructor
public class NotificationController {
    private final NotificationService notificationService; // Injection du service

    // Récupère toutes les notifications de l'utilisateur connecté
    @GetMapping("/notifications")
    public List<Notification> getNotifications(@AuthenticationPrincipal User user) {
        return notificationService.getNotificationsForUser(user);
    }

    // Récupère toutes les notifications non lues de l'utilisateur connecté
    @GetMapping("/notifications/unread")
    public List<Notification> getUnreadNotifications(@AuthenticationPrincipal User user) {
        return notificationService.getUnreadNotificationsForUser(user);
    }

    // Marque une notification spécifique comme lue
    @PostMapping("/notifications/mark-as-read/{id}")
    public void markAsRead(@PathVariable Long id) {
        notificationService.markAsRead(id);
    }

    // Marque toutes les notifications de l'utilisateur connecté comme lues
    @PostMapping("/notifications/mark-all-as-read")
    public void markAllAsRead(@AuthenticationPrincipal User user) {
        notificationService.markAllAsRead(user);
    }
}