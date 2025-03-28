package fr.uge.booqin.observer;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.notification.Notification;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.service.notification.NotificationService;
@ExtendWith(MockitoExtension.class)
class CartNotificationObserverTest {

    @Mock
    private NotificationService notificationService;
    
    private CartNotificationObserver observer;
    private final String messageTemplate = "Rental notification: {0}";

    @BeforeEach
    void setUp() {
        observer = new CartNotificationObserver(notificationService, messageTemplate);
    }

    @Test
    void onBooksRented_shouldCreateNotificationForOwner() {
        // Arrange
        User borrower = new User();
        borrower.setUsername("borrower123");
        
        User owner = new User();
        owner.setId(1L);
        
        Book book = new Book();
        book.setId(100L);
        book.setTitle("Clean Code");

        // Act
        observer.onBooksRented(borrower, owner, book);

        // Assert
        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationService).saveNotification(captor.capture());
        
        Notification notification = captor.getValue();
        assertThat(notification.getUser()).isEqualTo(owner);
        assertThat(notification.getResourceId()).isEqualTo(100L);
        assertThat(notification.getResourceType()).isEqualTo(Notification.ResourceType.BOOK);
        assertThat(notification.getType()).isEqualTo(Notification.NotificationType.LOAN_RESPONSE);

        assertThat(notification.getContent()).isEqualTo("Rental notification: {0} borrower123.");
    }
}