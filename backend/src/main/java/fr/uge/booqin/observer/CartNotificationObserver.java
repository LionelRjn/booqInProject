package fr.uge.booqin.observer;

import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.notification.Notification;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.service.notification.NotificationService;
import fr.uge.booqin.service.user.UserService;
import lombok.AllArgsConstructor;
import org.aspectj.apache.bcel.util.ClassPath;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.stream.Collectors;

/**
 * Observer for cart-related notifications. This observer is triggered when books are rented, creating notifications
 * for the owners of the books about the rental.
 */
@Service
@PropertySource("classpath:messages.properties")
public class CartNotificationObserver implements CartObserver {

    private final NotificationService notificationService;


    private final String notificationTopic;


    public CartNotificationObserver(NotificationService notificationService, @Value("${observer.payment.notification.message}") String notificationTopic) {
        this.notificationService = notificationService;
        this.notificationTopic = notificationTopic;
    }
    /**
     * Triggered when books are rented. Creates notifications for the owners of the rented books.
     *
     */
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