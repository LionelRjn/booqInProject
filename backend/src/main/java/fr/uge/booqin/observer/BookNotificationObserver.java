package fr.uge.booqin.observer;

import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.notification.Notification;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.service.follow.UserFollowService;
import fr.uge.booqin.service.notification.NotificationService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.text.MessageFormat;


/// Observer implementation for book-related activities.
///
/// Handles creation and distribution of notifications for:
/// - Comments on books
/// - Votes on books
/// Notifications are sent to all followers of the book.
///
/// Uses message templates configured in messages.properties:
/// - observer.user.book.comment.notification.message
/// - observer.user.book.vote.notification.message
@Service
public class BookNotificationObserver extends AbstractActivityObserver<Book> implements BookObserver {

  /// Constructs a new book notification observer.
  ///
  /// @param notificationService Service for persisting notifications
  /// @param commentMessageTemplate Template for comment notifications
  /// @param voteMessageTemplate Template for vote notifications
  /// @param userFollowService Service for managing user follows
  public BookNotificationObserver(NotificationService notificationService,
                                  @Value("${observer.user.book.comment.notification.message}") String commentMessageTemplate,
                                  @Value("${observer.user.book.vote.notification.message}") String voteMessageTemplate,
                                  UserFollowService userFollowService) {
    super(notificationService, commentMessageTemplate, voteMessageTemplate, userFollowService);
  }

  /// Gets the title of the book for notifications.
  @Override  String getResourceTitle(Book book) { return book.getTitle(); } // Pas de titre pour l'ID seul

  /// Gets the ID of the book for notifications.
  @Override  Long getResourceId(Book book) { return book.getId(); }

  /// Returns COMMENT as the resource type for comment notifications.
  @Override  Notification.ResourceType getCommentResourceType() { return Notification.ResourceType.COMMENT; }

  /// Returns USER as the resource type for vote notifications.
  @Override  Notification.ResourceType getVoteResourceType() { return Notification.ResourceType.USER; }

  /// Handles book comment events and notifies all followers.
  ///
  /// @param user The user who commented
  /// @param book The book that was commented on
  @Override
  public void onComment(User user, Book book) {
    String message = MessageFormat.format(commentMessageTemplate, user.getUsername(), book.getTitle());
    for (var follower : book.getFollowers()) {
      createAndSaveNotification(follower.getUser(), book, getCommentResourceType(), message);
    }

  }

  /// Handles book vote events and notifies all followers.
  ///
  /// @param user The user who voted
  /// @param book The book that was voted on
  @Override
  public void onVote(User user, Book book) {
    String message = MessageFormat.format(voteMessageTemplate, user.getUsername(), book.getTitle());
    for (var follower : book.getFollowers()) {
      createAndSaveNotification(follower.getUser(), book, getCommentResourceType(), message);
    }
  }
}