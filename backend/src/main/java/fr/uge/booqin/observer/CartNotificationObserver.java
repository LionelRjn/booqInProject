package fr.uge.booqin.observer;

import fr.uge.booqin.hibernate.entity.notification.Notification;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.service.notification.NotificationService;
import fr.uge.booqin.service.user.UserService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Set;


@Service
@AllArgsConstructor
public class CartNotificationObserver implements CartObserver {

    private final NotificationService notificationService;
    private final UserService userService;

    @Override
    public void onBooksRented(String username, Set<Long> bookIds) {
        System.out.println("enter in method new notification: " );
        User renter = userService.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + username));

        for (Long bookId : bookIds) {
            User bookOwner = userService.findOwnerOfBook(bookId)
                    .orElseThrow(() -> new IllegalArgumentException("Owner not found for book: " + bookId));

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