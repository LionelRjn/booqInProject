package fr.uge.booqin.rest.notification;

import fr.uge.booqin.hibernate.entity.notification.Notification;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.model.notification.NotificationDTO;
import fr.uge.booqin.service.notification.NotificationService;
import fr.uge.booqin.service.user.UserService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

/// Contrôleur REST pour la gestion des notifications.
///
/// Gère les endpoints pour :
/// - Récupération des notifications
/// - Suppression de notifications
///
/// @route /api/v1
@RestController
@RequestMapping("/api/v1")
@AllArgsConstructor
public class NotificationRestController {

    private final NotificationService notificationService;
    private final UserService userService;


    /// Retrieves all notifications for the authenticated user.
    ///
    /// @param principal Authenticated user
    /// @return ResponseEntity<List<NotificationDTO>> with:
    ///         - List of notifications (200 OK)
    ///         - 404 error if user not found
    /// @throws UsernameNotFoundException If the user doesn't exist
    @GetMapping("/notifications")
    public ResponseEntity<List<NotificationDTO>> getNotifications(Principal principal) {
        var user = userService.findByUsername(principal.getName())
                .orElseThrow(() -> new UsernameNotFoundException("User not found during book follow"));

        List<Notification> notifications = notificationService.getNotificationsForUser(user);
        return ResponseEntity.ok(notifications.stream().map(NotificationDTO::from).toList());
    }

    /// Deletes a specific notification.
    ///
    /// @param id ID of the notification to delete
    /// @return ResponseEntity<Void> with:
    ///         - 204 No Content on success
    @DeleteMapping("notifications/{id}")
    public ResponseEntity<Void> deleteNotification(@PathVariable Long id) {
        notificationService.deleteNotification(id);
        return ResponseEntity.noContent().build();
    }

    /// Deletes all notifications for the authenticated user.
    ///
    /// @param user Authenticated user (injected)
    /// @return ResponseEntity<Void> with:
    ///         - 204 No Content on success
    @DeleteMapping("/notifications")
    public ResponseEntity<Void> deleteAllNotifications(@AuthenticationPrincipal User user) {
        notificationService.deleteAllNotificationsForUser(user);
        return ResponseEntity.noContent().build();
    }
}