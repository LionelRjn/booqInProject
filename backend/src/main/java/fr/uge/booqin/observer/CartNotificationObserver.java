package fr.uge.booqin.observer;

import fr.uge.booqin.hibernate.entity.notification.Notification;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.service.notification.NotificationService;
import fr.uge.booqin.service.user.UserService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.stream.Collectors;

/**
 * Observer for cart-related notifications. This observer is triggered when books are rented, creating notifications
 * for the owners of the books about the rental.
 */
@Service
@AllArgsConstructor
public class CartNotificationObserver implements CartObserver {

    private final NotificationService notificationService;
    private final UserService userService;

    /**
     * Triggered when books are rented. Creates notifications for the owners of the rented books.
     *
     * @param username The username of the renter
     * @param bookIds A set of book IDs that are rented
     */
    @Override
    public void onBooksRented(String username, Set<Long> bookIds) {
        System.out.println("enter in method new notification: " );
        User renter = userService.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + username));
        System.out.println("Books :" + bookIds.stream().map(Object::toString).collect(Collectors.joining(", ")));
        for (var bookId : bookIds) {
            User bookOwner = userService.findOwnerOfBook(bookId)
                    .orElseThrow(() -> new IllegalArgumentException("Owner not found for book: " + bookId));
            System.out.println("Owner found: " + bookOwner.getUsername());
            Notification notification = new Notification(
                    bookOwner,
                    bookId,
                    Notification.ResourceType.BOOK,
                    Notification.NotificationType.LOAN_RESPONSE,
                    "Votre livre a été loué par " + renter.getUsername() + "."
            );
            System.out.println("create new notification: " );
            notificationService.saveNotification(notification);
        }
    }
}