package fr.uge.booqin.observer;

import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.notification.Notification;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.service.follow.UserFollowService;
import fr.uge.booqin.service.notification.NotificationService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.text.MessageFormat;
import java.util.List;

/// Observer implementation for user-book interaction notifications.
///
/// Handles creation and distribution of notifications for:
/// - Comments on books
/// - Votes on books
///
/// Notifications are sent to all followers of the user who performed the action.
/// Uses message templates configured in application properties.
@Service
public class UserBookNotificationObserver extends AbstractActivityObserver<Book> implements UserBookNotification {

    public UserBookNotificationObserver(NotificationService notificationService,
                                        @Value("${observer.user.book.comment.notification.message}") String commentMessageTemplate,
                                        @Value("${observer.user.book.vote.notification.message}") String voteMessageTemplate,
                                        UserFollowService userFollowService) {
        super(notificationService, commentMessageTemplate, voteMessageTemplate, userFollowService);
    }

    @Override  String getResourceTitle(Book book) { return book.getTitle(); }
    @Override  Long getResourceId(Book book) { return book.getId(); }
    @Override  Notification.ResourceType getCommentResourceType() { return Notification.ResourceType.COMMENT; }
    @Override  Notification.ResourceType getVoteResourceType() { return Notification.ResourceType.USER; }


    /// Handles book comment events and notifies the commenter's followers.
    ///
    /// @param user The user who commented
    /// @param book The book that was commented on
    @Override
    public void onComment(User user, Book book) {
        String message = MessageFormat.format(commentMessageTemplate, user.getUsername(), book.getTitle());
        List<User> followers = userFollowService.findAllUsersByEntity(user.getId());
        for (var follower : followers) {
            createAndSaveNotification(follower, book, getCommentResourceType(), message);
        }

    }

    /// Handles book vote events and notifies the voter's followers.
    ///
    /// @param user The user who voted
    /// @param book The book that was voted on
    @Override
    public void onVote(User user, Book book) {
        String message = MessageFormat.format(voteMessageTemplate, user.getUsername(), book.getTitle());
        List<User> followers = userFollowService.findAllUsersByEntity(user.getId());
        for (var follower : followers) {
            createAndSaveNotification(follower, book, getCommentResourceType(), message);
        }
    }
}