package fr.uge.booqin.observer;

import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.notification.Notification;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.service.notification.NotificationService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Service;

/// Observer for cart-related notifications.
///
/// Handles creation of notifications when books are rented,
/// informing book owners about the rental activity.
///
/// Uses message templates configured in messages.properties:
/// - observer.payment.notification.message
@Service
@PropertySource("classpath:messages.properties")
public class CartNotificationObserver implements CartObserver {

  private final NotificationService notificationService;
  private final String notificationTopic;


  public CartNotificationObserver(NotificationService notificationService, @Value("${observer.payment.notification.message}") String notificationTopic) {
    this.notificationService = notificationService;
    this.notificationTopic = notificationTopic;
  }

  /// Handles book rental events and creates owner notifications.
  ///
  /// Creates a notification containing:
  /// - Borrower username
  /// - Book information
  /// - Loan status
  ///
  /// @param borrower User who rented the book
  /// @param owner User who owns the book
  /// @param book Book that was rented
  @Override
  public void onBooksRented(User borrower, User owner, Book book) {
    Notification notification = new Notification(
      owner,
      book.getId(),
      Notification.ResourceType.BOOK,
      Notification.NotificationType.LOAN_RESPONSE,
      notificationTopic + " " + borrower.getUsername() + "."
    );
    notificationService.saveNotification(notification);
  }
}