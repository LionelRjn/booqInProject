package fr.uge.booqin.repository.notification;

import static org.assertj.core.api.Assertions.assertThat;

import fr.uge.booqin.hibernate.entity.notification.Notification;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.utils.MockUserUtils;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.TestPropertySource;

import java.time.LocalDateTime;
import java.util.List;

@DataJpaTest
class NotificationRepositoryTest {

    @Autowired
    private NotificationRepository notificationRepository;
    
    @Autowired
    private TestEntityManager entityManager;
    
    private User user1;
    private User user2;

    @BeforeEach
    void setUp() {
        user1 = entityManager.persist(MockUserUtils.withUsername("Lionel"));
        
        user2 = entityManager.persist(MockUserUtils.withUsername("Sami"));
        
        createNotifications(user1, 3);
        createNotifications(user2, 2);
        
        entityManager.flush();
        entityManager.clear();
    }

    private void createNotifications(User user, int count) {
        for (int i = 0; i < count; i++) {
            Notification notification = new Notification();
            notification.setUser(user);
            notification.setCreatedAt(LocalDateTime.now().minusMinutes(i));
            entityManager.persist(notification);
        }
    }

    @Test
    void findByUserOrderByCreatedAtDesc_shouldReturnSortedNotifications() {
        // Act
        List<Notification> result = notificationRepository.findByUserOrderByCreatedAtDesc(user1);
        
        // Assert
        assertThat(result).hasSize(3);
        assertThat(result)
            .extracting(Notification::getUser)
            .containsOnly(user1);
        
        assertThat(result)
            .extracting(Notification::getCreatedAt)
            .isSortedAccordingTo((d1, d2) -> d2.compareTo(d1)); // Vérifie l'ordre décroissant
    }

    @Test
    void findByUserOrderByCreatedAtDesc_whenNoNotifications_shouldReturnEmptyList() {
        // Arrange
        User newUser = entityManager.persist(MockUserUtils.withUsername("Yann"));
        entityManager.flush();
        
        // Act
        List<Notification> result = notificationRepository.findByUserOrderByCreatedAtDesc(newUser);
        
        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    void findByUserOrderByCreatedAtDesc_shouldOnlyReturnNotificationsForTargetUser() {
        // Act
        List<Notification> user1Notifications = notificationRepository.findByUserOrderByCreatedAtDesc(user1);
        List<Notification> user2Notifications = notificationRepository.findByUserOrderByCreatedAtDesc(user2);
        
        // Assert
        assertThat(user1Notifications)
            .hasSize(3)
            .allMatch(n -> n.getUser().equals(user1));
        
        assertThat(user2Notifications)
            .hasSize(2)
            .allMatch(n -> n.getUser().equals(user2));
    }

    @Test
    void findByUserOrderByCreatedAtDesc_shouldFetchUserEagerly() {
        // Act
        List<Notification> result = notificationRepository.findByUserOrderByCreatedAtDesc(user1);
        
        // Assert
        assertThat(result).isNotEmpty();
        result.forEach(n -> {
            User user = n.getUser();
            assertThat(user).isNotNull();
            assertThat(user.getId()).isNotNull();
            assertThat(user.getUsername()).isEqualTo("Lionel");
        });
    }
}