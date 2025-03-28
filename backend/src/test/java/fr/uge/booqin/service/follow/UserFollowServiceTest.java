package fr.uge.booqin.service.follow;

import fr.uge.booqin.hibernate.entity.CompositeKeyUser;
import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.hibernate.entity.follow.CollectionFollow;
import fr.uge.booqin.hibernate.entity.follow.UserFollow;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.repository.follow.CollectionFollowRepository;
import fr.uge.booqin.repository.follow.UserFollowRepository;
import fr.uge.booqin.repository.user.UserRepository;
import fr.uge.booqin.utils.MockBookUtils;
import fr.uge.booqin.utils.MockCollectionUtils;
import fr.uge.booqin.utils.MockUserUtils;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class UserFollowServiceTest {

    @Mock
    private EntityManager entityManager;

    @Mock
    private UserFollowRepository userFollowRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserFollowService userFollowService;

    private User user;
    private User followedUser;
    private UserFollow userFollow;
    private BookCollection collection;
    private Book book;

    @BeforeEach
    void setUp() {
        user = MockUserUtils.withUsername("Lionel");
        user.setId(1L);

        followedUser = MockUserUtils.withUsername("Sami");
        followedUser.setId(2L);

        userFollow = new UserFollow(user, followedUser);

        book = MockBookUtils.fromName("Java");
        book.setId(1L);

        collection = MockCollectionUtils.withTitleAndUser("Test Collection", followedUser);
        collection.setId(1L);
        collection.setVisible(true);
        collection.setBooks(new HashSet<>(Set.of(book)));
    }

    @Test
    void subscribe_shouldCreateFollowRelationship() {
        when(userFollowRepository.findAllFollowingUsers(user.getUsername())).thenReturn(new ArrayList<>());
        when(userRepository.findUserWithCollections(followedUser.getId())).thenReturn(Optional.of(followedUser));
        when(userRepository.findUserWithCollections(user.getId())).thenReturn(Optional.of(user));
        when(entityManager.merge(any(UserFollow.class))).thenReturn(userFollow);

        userFollowService.subscribe(user, followedUser);

        verify(userFollowRepository).save(userFollow);
        verify(userRepository).save(user);
        assertTrue(user.getFollowingUsers().contains(userFollow));
        assertTrue(followedUser.getFollowers().contains(userFollow));
    }

    @Test
    void unsubscribe_shouldRemoveFollowRelationship() {
        when(userFollowRepository.findByUserAndEntity(user.getUsername(), followedUser)).thenReturn(userFollow);
        when(userFollowRepository.findAllFollowingUsers(user.getUsername())).thenReturn(new ArrayList<>(Set.of(userFollow)));
        when(userFollowRepository.findAllFollowers(followedUser.getUsername())).thenReturn(new ArrayList<>(Set.of(userFollow)));

        userFollowService.unsubscribe(user, followedUser);

        verify(userFollowRepository).deleteById(new CompositeKeyUser(user.getId(), followedUser.getId()));
        assertFalse(user.getFollowingUsers().contains(userFollow));
        assertFalse(followedUser.getFollowers().contains(userFollow));
    }

    @Test
    void isFollowing_shouldReturnTrueWhenFollowing() {
        when(userFollowRepository.existsByUserAndEntity(user, followedUser)).thenReturn(true);
        boolean result = userFollowService.isFollowing(user, followedUser);
        assertTrue(result);
    }

    @Test
    void findFollows_shouldReturnFollowedUsers() {
        when(userFollowRepository.findAllEntityByUser(user.getUsername())).thenReturn(List.of(followedUser));

        Set<User> result = userFollowService.findFollows(user);

        assertEquals(1, result.size());
        assertTrue(result.contains(followedUser));
    }

    @Test
    void findAllUsersByEntity_shouldReturnFollowers() {
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(userFollowRepository.findAllUsersByEntity(user.getUsername())).thenReturn(List.of(followedUser));

        List<User> result = userFollowService.findAllUsersByEntity(user.getId());

        assertEquals(1, result.size());
        assertTrue(result.contains(followedUser));
    }

    @Test
    void subscribeOrUnsubscribeToUser_shouldSubscribeWhenNotFollowing() {
        when(userRepository.findById(followedUser.getId())).thenReturn(Optional.of(followedUser));
        when(userFollowRepository.existsByUserAndEntity(user, followedUser)).thenReturn(false);
        when(userFollowRepository.findAllFollowingUsers(user.getUsername())).thenReturn(new ArrayList<>());
        when(userRepository.findUserWithCollections(followedUser.getId())).thenReturn(Optional.of(followedUser));
        when(userRepository.findUserWithCollections(user.getId())).thenReturn(Optional.of(user));
        when(entityManager.merge(any(UserFollow.class))).thenReturn(userFollow);

        boolean result = userFollowService.subscribeOrUnsubscribeToUser(user, followedUser.getId());

        assertFalse(result);
        verify(userFollowRepository).save(any(UserFollow.class));
    }

    @Test
    void findAllFollowedUsersCollections_shouldReturnCollectionsFromFollowedUsers() {
        followedUser.setCollections(new ArrayList<>(Set.of(collection)));
        UserFollow follow = new UserFollow();
        follow.setEntity(followedUser);

        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(userFollowRepository.findAllFollowingUsers(user.getUsername())).thenReturn(List.of(follow));
        when(userRepository.findUserWithCollections(followedUser.getId())).thenReturn(Optional.of(followedUser));

        List<BookCollection> result = userFollowService.findAllFollowedUsersCollections(user);

        assertEquals(1, result.size());
        assertEquals(followedUser.getUsername() + "'s Books", result.get(0).getTitle());
    }

    @Test
    void findFollowedCollection_shouldReturnUserCollection() {
        followedUser.setCollections(new ArrayList<>(Set.of(collection)));
        when(userRepository.findUserWithCollections(followedUser.getId())).thenReturn(Optional.of(followedUser));

        BookCollection result = userFollowService.findFollowedCollection(followedUser.getId());

        assertEquals(followedUser.getUsername() + "'s Books", result.getTitle());
        assertTrue(result.getBooks().contains(book));
    }
}