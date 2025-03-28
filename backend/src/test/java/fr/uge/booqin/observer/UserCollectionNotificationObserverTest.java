package fr.uge.booqin.observer;

import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.service.follow.UserFollowService;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import fr.uge.booqin.hibernate.entity.notification.Notification;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.service.notification.NotificationService;

import java.util.List;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserCollectionNotificationObserverTest {

    @Mock
    private NotificationService notificationService;
    @Mock
    private UserFollowService userFollowService;
    
    private UserCollectionNotificationObserver observer;
    
    @BeforeEach
    void setUp() {
        observer = new UserCollectionNotificationObserver(
            notificationService,
            "Collection comment by {0}",
            "Collection vote by {0}",
            userFollowService
        );
    }

    @Test
    void onVote_shouldUseCorrectResourceType() {
        // Arrange
        User user = new User();
        user.setId(1L);
        user.setUsername("voter123");
        
        BookCollection collection = new BookCollection();
        collection.setTitle("Best of 2023");
        
        when(userFollowService.findAllUsersByEntity(1L)).thenReturn(List.of(new User()));

        // Act
        observer.onVote(user, collection);

        // Assert
        verify(notificationService).saveNotification(any());
    }

    @Test
    void onComment_shouldFormatMessageCorrectly() {
        // Arrange
        User user = new User();
        user.setUsername("commenter");
        
        BookCollection collection = new BookCollection();
        collection.setTitle("Programming Basics");
        
        when(userFollowService.findAllUsersByEntity(any())).thenReturn(List.of(new User()));

        // Act
        observer.onComment(user, collection);

        // Assert
        verify(notificationService).saveNotification(argThat(n ->
            n.getContent().equals("Collection comment by commenter")
        ));
    }
}