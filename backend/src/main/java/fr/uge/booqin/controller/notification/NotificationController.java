package fr.uge.booqin.controller.notification;


import fr.uge.booqin.hibernate.entity.notification.Notification;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.service.notification.NotificationService;
import lombok.AllArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller for managing user notifications (retrieving and marking notifications as read).
 */
@Controller
@AllArgsConstructor
public class NotificationController {
    private final NotificationService notificationService; // Injection du service


    @ModelAttribute("items") // Permet de rendre cette liste dispo sur toutes les pages
    public List<String> populateItems() {
        return List.of("Livre 1", "Livre 2", "Livre 3", "Livre 4");
    }

    /**
     * Retrieves all notifications for the currently logged-in user.
     *
     * @param user The currently logged-in user, injected using @AuthenticationPrincipal
     * @return A list of notifications for the user
     */
    @GetMapping("/notifications")
    public List<Notification> getNotifications(@AuthenticationPrincipal User user) {
        return notificationService.getNotificationsForUser(user);
    }

    /**
     * Retrieves all unread notifications for the currently logged-in user.
     *
     * @param user The currently logged-in user, injected using @AuthenticationPrincipal
     * @return A list of unread notifications for the user
     */
    @GetMapping("/notifications/unread")
    public List<Notification> getUnreadNotifications(@AuthenticationPrincipal User user) {
        return notificationService.getUnreadNotificationsForUser(user);
    }

    /**
     * Marks a specific notification as read.
     *
     * @param id The ID of the notification to mark as read
     */
    @PostMapping("/notifications/mark-as-read/{id}")
    public void markAsRead(@PathVariable Long id) {
        notificationService.markAsRead(id);
    }

    /**
     * Marks all notifications for the currently logged-in user as read.
     *
     * @param user The currently logged-in user, injected using @AuthenticationPrincipal
     */
    @PostMapping("/notifications/mark-all-as-read")
    public void markAllAsRead(@AuthenticationPrincipal User user) {
        notificationService.markAllAsRead(user);
    }
}