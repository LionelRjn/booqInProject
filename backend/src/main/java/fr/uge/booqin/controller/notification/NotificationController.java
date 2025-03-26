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

}