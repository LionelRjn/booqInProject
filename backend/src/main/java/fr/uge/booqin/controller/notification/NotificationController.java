package fr.uge.booqin.controller.notification;


import fr.uge.booqin.hibernate.entity.notification.Notification;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.service.notification.NotificationService;
import lombok.AllArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

/// Controller for managing user notification operations.
///
/// Handles retrieval and status updates for user notifications.
/// Provides endpoints for:
/// - Fetching all notifications for authenticated users
@Controller
@AllArgsConstructor
public class NotificationController {
  private final NotificationService notificationService;


  /// Retrieves all notifications for the authenticated user.
  ///
  /// @param user Authenticated user (injected via Spring Security)
  /// @return List<Notification> Sorted collection of user notifications
  ///         (typically ordered by creation date, newest first)
  @GetMapping("/notifications")
  public List<Notification> getNotifications(@AuthenticationPrincipal User user) {
    return notificationService.getNotificationsForUser(user);
  }

}