package fr.uge.booqin.observer;


import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.hibernate.entity.notification.Notification;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.service.follow.UserFollowService;
import fr.uge.booqin.service.notification.NotificationService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.text.MessageFormat;
import java.util.List;

/// Observer for user-collection interaction notifications.
///
/// Handles creation and distribution of notifications for:
/// - Comments on collections
/// - Votes on collections
///
/// Notifications are sent to all followers of the user
/// who performed the action. Uses message templates configured
/// in application properties.
@Service
public class UserCollectionNotificationObserver extends AbstractActivityObserver<BookCollection> implements UserCollectionNotification {
    
    public UserCollectionNotificationObserver(NotificationService notificationService,
                                              @Value("${observer.user.collection.comment.notification.message}") String commentMessageTemplate,
                                              @Value("${observer.user.collection.vote.notification.message}") String voteMessageTemplate,
                                              UserFollowService userFollowService) {
        super(notificationService, commentMessageTemplate, voteMessageTemplate, userFollowService);
    }


    /// Gets the collection title for notifications.
    /// @param collection The target collection
    /// @return The collection title
    @Override  String getResourceTitle(BookCollection collection) { return collection.getTitle(); }

    /// Gets the collection ID for notifications.
    /// @param collection The target collection
    /// @return The collection ID
    @Override  Long getResourceId(BookCollection collection) { return collection.getId(); }

    /// Defines the resource type for comment notifications.
    /// @return The COMMENT resource type
    @Override  Notification.ResourceType getCommentResourceType() { return Notification.ResourceType.COMMENT; }

    /// Defines the resource type for vote notifications.
    /// @return The USER resource type
    @Override  Notification.ResourceType getVoteResourceType() { return Notification.ResourceType.USER; }



    /// Handles collection comment events.
    ///
    /// @param user The user who commented
    /// @param collection The commented collection
    @Override
    public void onComment(User user, BookCollection collection) {
        String message = MessageFormat.format(commentMessageTemplate, user.getUsername(), collection.getTitle());
        List<User> followers = userFollowService.findAllUsersByEntity(user.getId());
        for (var follower : followers) {
            createAndSaveNotification(follower, collection, getCommentResourceType(), message);
        }

    }

    /// Handles collection vote events.
    ///
    /// @param user The user who voted
    /// @param collection The voted collection
    @Override
    public void onVote(User user, BookCollection collection) {
        String message = MessageFormat.format(voteMessageTemplate, user.getUsername(), collection.getTitle());
        List<User> followers = userFollowService.findAllUsersByEntity(user.getId());
        for (var follower : followers) {
            createAndSaveNotification(follower, collection, getCommentResourceType(), message);
        }
    }
}