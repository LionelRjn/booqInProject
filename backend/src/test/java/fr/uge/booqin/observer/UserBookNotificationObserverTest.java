package fr.uge.booqin.observer;

import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.service.follow.UserFollowService;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import fr.uge.booqin.hibernate.entity.notification.Notification;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.service.notification.NotificationService;

import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserBookNotificationObserverTest {

    @Mock
    private NotificationService notificationService;
    @Mock
    private UserFollowService userFollowService;
    
    private UserBookNotificationObserver observer;
    
    @BeforeEach
    void setUp() {
        observer = new UserBookNotificationObserver(
            notificationService,
            "Comment on {1} by {0}",
            "Vote on {1} by {0}",
            userFollowService
        );
    }

    @Test
    void onComment_shouldNotifyUserFollowers() {
        // Arrange
        User user = new User();
        user.setId(1L);
        user.setUsername("bookLover");
        
        Book book = new Book();
        book.setTitle("Design Patterns");
        book.setId(50L);
        
        when(userFollowService.findAllUsersByEntity(1L)).thenReturn(List.of(new User(), new User()));

        // Act
        observer.onComment(user, book);

        // Assert
        verify(notificationService, times(2)).saveNotification(argThat(n ->
            n.getContent().equals("Comment on Design Patterns by bookLover") &&
            n.getResourceType() == Notification.ResourceType.COMMENT
        ));
    }

    @Test
    void onVote_withNoFollowers_shouldDoNothing() {
        // Arrange
        User user = new User();
        user.setId(1L);
        
        Book book = new Book();
        when(userFollowService.findAllUsersByEntity(1L)).thenReturn(Collections.emptyList());

        // Act
        observer.onVote(user, book);

        // Assert
        verify(notificationService, never()).saveNotification(any());
    }
}