package fr.uge.booqin.observer;

import fr.uge.booqin.hibernate.entity.notification.Notification;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.service.follow.UserFollowService;
import fr.uge.booqin.service.notification.NotificationService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;

/// Abstract base class for observing and notifying about user activities.
///
/// Provides template methods for handling comment and vote notifications,
/// with customizable message templates loaded from properties files.
///
/// @param <T> The type of resource being observed (Book, Collection, etc.)
/// @property commentMessageTemplate Message template for comment notifications
/// @property voteMessageTemplate Message template for vote notifications
@PropertySource("classpath:messages.properties")
public abstract class AbstractActivityObserver<T> {
    final NotificationService notificationService;
    final String commentMessageTemplate;
    final String voteMessageTemplate;
    final UserFollowService userFollowService;

    /// Constructs a new activity observer with required dependencies.
    ///
    /// @param notificationService Service for persisting notifications
    /// @param commentMessageTemplate Template for comment notifications
    /// @param voteMessageTemplate Template for vote notifications
    /// @param userFollowService Service for managing user follows
    protected AbstractActivityObserver(NotificationService notificationService,
                                       @Value("${observer.user.comment.notification.message}") String commentMessageTemplate,
                                       @Value("${observer.user.vote.notification.message}") String voteMessageTemplate, UserFollowService userFollowService) {
        this.notificationService = notificationService;
        this.commentMessageTemplate = commentMessageTemplate;
        this.voteMessageTemplate = voteMessageTemplate;
        this.userFollowService = userFollowService;
    }

    /// Gets the display title of the observed resource.
    /// Must be implemented by concrete observers.
    abstract String getResourceTitle(T resource);

    /// Gets the unique identifier of the observed resource.
    /// Must be implemented by concrete observers.
    abstract Long getResourceId(T resource);

    /// Gets the resource type for comment notifications.
    /// Must be implemented by concrete observers.
    abstract Notification.ResourceType getCommentResourceType();

    /// Gets the resource type for vote notifications.
    /// Must be implemented by concrete observers.
    abstract Notification.ResourceType getVoteResourceType();

    /// Creates and persists a notification for user activity.
    ///
    /// @param user The user who performed the activity
    /// @param resource The affected resource
    /// @param resourceType Type of the resource
    /// @param message Complete notification message
    protected void createAndSaveNotification(User user, T resource, Notification.ResourceType resourceType, String message) {
        var notification = new Notification(user, getResourceId(resource), resourceType, Notification.NotificationType.USER_ACTIVITY, message);
        notificationService.saveNotification(notification);
    }

    /// Handles comment activity and generates appropriate notification.
    ///
    /// @param user The user who commented
    /// @param resource The resource that was commented on
    public void onComment(User user, T resource) {
        String message = String.format("%s %s %s", user.getUsername(), commentMessageTemplate, getResourceTitle(resource));
        createAndSaveNotification(user, resource, getCommentResourceType(), message);
    }

    /// Handles vote activity and generates appropriate notification.
    ///
    /// @param user The user who voted
    /// @param resource The resource that was voted on
    public void onVote(User user, T resource) {
        String message = String.format("%s %s %s",
          user.getUsername(),
          voteMessageTemplate,
          getResourceTitle(resource));
        createAndSaveNotification(user, resource, getVoteResourceType(), message);
    }
}