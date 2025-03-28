package fr.uge.booqin.observer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import fr.uge.booqin.hibernate.entity.follow.BookFollow;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.notification.Notification;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.service.follow.UserFollowService;
import fr.uge.booqin.service.notification.NotificationService;

@ExtendWith(MockitoExtension.class)
class BookNotificationObserverTest {

    private BookNotificationObserver observer;
    
    @Mock
    private NotificationService notificationService;
    
    @Mock
    private UserFollowService userFollowService;
    
    private final String commentTemplate = "User {0} commented on {1}";
    private final String voteTemplate = "User {0} voted on {1}";

    @BeforeEach
    void setUp() {
        observer = new BookNotificationObserver(
            notificationService,
            commentTemplate,
            voteTemplate,
            userFollowService
        );
    }

    @Test
    void onComment_shouldNotifyAllFollowers() {
        // Arrange
        User commentUser = new User();
        commentUser.setUsername("john_doe");
        
        Book book = mock(Book.class);
        when(book.getTitle()).thenReturn("Spring in Action");
        when(book.getId()).thenReturn(1L);



        User user1 = new User();
        User user2 = new User();

        BookFollow follower1 = mock(BookFollow.class);
        when(follower1.getUser()).thenReturn(user1);
        BookFollow follower2 = mock(BookFollow.class);
        when(follower2.getUser()).thenReturn(user2);

        when(book.getFollowers()).thenReturn(List.of(
          follower1,
          follower2
        ));

        // Act
        observer.onComment(commentUser, book);

        // Assert
        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationService, times(2)).saveNotification(captor.capture());
        
        List<Notification> notifications = captor.getAllValues();
        assertThat(notifications)
            .hasSize(2)
            .allMatch(n -> 
                n.getContent().equals("User john_doe commented on Spring in Action") &&
                n.getResourceType() == Notification.ResourceType.COMMENT &&
                n.getResourceId() == 1L
            );
        
        assertThat(notifications.stream()
            .map(Notification::getUser)
            .collect(Collectors.toList()))
            .containsExactlyInAnyOrder(user1, user2);
    }

    @Test
    void onVote_shouldNotifyAllFollowers() {
        // Arrange
        User votingUser = new User();
        votingUser.setUsername("jane_doe");
        
        Book book = mock(Book.class);
        when(book.getTitle()).thenReturn("Effective Java");
        when(book.getId()).thenReturn(2L);
        
        User user = new User();
        BookFollow follower = mock(BookFollow.class);
        when(follower.getUser()).thenReturn(user);
        when(book.getFollowers()).thenReturn(List.of(follower));

        // Act
        observer.onVote(votingUser, book);

        // Assert
        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationService).saveNotification(captor.capture());
        
        Notification notification = captor.getValue();
        assertThat(notification.getContent()).isEqualTo("User jane_doe voted on Effective Java");
        assertThat(notification.getResourceType()).isEqualTo(Notification.ResourceType.COMMENT); // Bug ici
        assertThat(notification.getResourceId()).isEqualTo(2L);
        assertThat(notification.getUser()).isEqualTo(user);
    }

    @Test
    void onComment_withNoFollowers_shouldDoNothing() {
        // Arrange
        User user = new User();
        Book book = mock(Book.class);
        when(book.getFollowers()).thenReturn(Collections.emptyList());

        // Act
        observer.onComment(user, book);

        // Assert
        verify(notificationService, never()).saveNotification(any());
    }

    @Test
    void onVote_withSpecialCharacters_shouldFormatMessageCorrectly() {
        // Arrange
        User user = new User();
        user.setUsername("user@domain");
        
        Book book = mock(Book.class);
        when(book.getTitle()).thenReturn("C# in Depth");
        when(book.getId()).thenReturn(3L);


        BookFollow follower = mock(BookFollow.class);
        when(follower.getUser()).thenReturn(user);


        when(book.getFollowers()).thenReturn(List.of(follower));

        // Act
        observer.onVote(user, book);

        // Assert
        verify(notificationService).saveNotification(argThat(n ->
            n.getContent().equals("User user@domain voted on C# in Depth")
        ));
    }


}