package fr.uge.booqin.observer;
import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.repository.collection.CollectionRepository;
import fr.uge.booqin.repository.user.UserRepository;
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
import java.util.Optional;

import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class CollectionNotificationObserverTest {

    @Mock
    private NotificationService notificationService;
    @Mock
    private UserFollowService userFollowService;
    @Mock
    private CollectionRepository collectionRepository;
    @Mock
    private UserRepository userRepository;
    
    private CollectionNotificationObserver observer;
    
    @BeforeEach
    void setUp() {
        observer = new CollectionNotificationObserver(
            notificationService,
            userFollowService,
            collectionRepository,
            "Book {0} added",
            "Collection {0} updated",
            "Collection {0} deleted",
            "Collection by {0} created",
            "User {0} commented on {1}",
            "User {0} voted on {1}",
            userRepository
        );
    }

    @Test
    void onBookAddedToCollection_shouldNotifyFollowers() {
        // Arrange
        User user = new User();
        user.setId(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        
        BookCollection collection = new BookCollection();
        collection.setId(10L);
        collection.setTitle("My Tech Books");
        collection.setVisible(true);
        
        when(userFollowService.findAllUsersByEntity(1L)).thenReturn(List.of(new User(), new User()));

        // Act
        observer.onBookAddedToCollection(collection, 100L, 1L);

        // Assert
        verify(notificationService, times(2)).saveNotification(argThat(n ->
            n.getContent().equals("Book My Tech Books added") &&
            n.getResourceType() == Notification.ResourceType.COLLECTION
        ));
    }

    @Test
    void onCollectionCreated_withInvisibleCollection_shouldNotNotify() {
        // Arrange
        User user = new User();
        user.setUsername("creator");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        
        BookCollection collection = new BookCollection();
        collection.setVisible(false);

        // Act
        observer.onCollectionCreated(collection, 1L);

        // Assert
        verify(notificationService, never()).saveNotification(any());
    }
}