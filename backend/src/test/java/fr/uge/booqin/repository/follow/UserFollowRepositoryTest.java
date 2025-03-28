package fr.uge.booqin.repository.follow;

import fr.uge.booqin.hibernate.entity.CompositeKeyUser;
import fr.uge.booqin.hibernate.entity.follow.UserFollow;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.utils.MockUserUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
public class UserFollowRepositoryTest {

    @Autowired
    private TestEntityManager em;

    @Autowired
    private UserFollowRepository userFollowRepository;

    private User user1;
    private User user2;
    private User user3;

    @BeforeEach
    void setUp() {
        user1 = em.persist(MockUserUtils.withUsername("Lionel"));
        user2 = em.persist(MockUserUtils.withUsername("Sami"));
        user3 = em.persist(MockUserUtils.withUsername("Yann"));

        em.flush();
    }

    @Test
    void existsByUserAndEntity_shouldReturnTrueWhenFollowExists() {
        var follow = em.persist( new UserFollow(user1, user2));
        em.flush();

        boolean exists = userFollowRepository.existsByUserAndEntity(user1, user2);

        assertTrue(exists);
    }

    @Test
    void existsByUserAndEntity_shouldReturnFalseWhenFollowDoesNotExist() {
        boolean exists = userFollowRepository.existsByUserAndEntity(user1, user2);
        assertFalse(exists);
    }

    @Test
    void findByUserAndEntity_shouldReturnSpecificUserFollow() {
        var follow = em.persist( new UserFollow(user1, user2));
        em.flush();

        UserFollow result = userFollowRepository.findByUserAndEntity("Lionel", user2);

        assertNotNull(result);
        assertEquals("Lionel", result.getUser().getUsername());
        assertEquals("Sami", result.getEntity().getUsername());
    }

    @Test
    void findAllEntityByUser_shouldReturnFollowedUsers() {
        var follow = em.persist( new UserFollow(user1, user2));
        var follow2 = em.persist( new UserFollow(user1, user3));
        em.flush();

        List<User> followedUsers = userFollowRepository.findAllEntityByUser("Lionel");

        assertEquals(2, followedUsers.size());
        assertTrue(followedUsers.stream().anyMatch(u -> u.getUsername().equals("Sami")));
        assertTrue(followedUsers.stream().anyMatch(u -> u.getUsername().equals("Yann")));
    }

    @Test
    void findAllUsersByEntity_shouldReturnFollowers() {
        var follow = em.persist( new UserFollow(user1, user3));
        var follow2 = em.persist( new UserFollow(user2, user3));
        em.flush();

        List<User> followers = userFollowRepository.findAllUsersByEntity("Yann");

        assertEquals(2, followers.size());
        assertTrue(followers.stream().anyMatch(u -> u.getUsername().equals("Lionel")));
        assertTrue(followers.stream().anyMatch(u -> u.getUsername().equals("Sami")));
    }

    @Test
    void deleteById_shouldRemoveFollowRelationship() {
        CompositeKeyUser id = new CompositeKeyUser(user1.getId(), user2.getId());
        UserFollow follow = new UserFollow(user1, user2);
        em.persist(follow);
        em.flush();

        userFollowRepository.deleteById(id);
        em.flush();

        assertFalse(userFollowRepository.existsByUserAndEntity(user1, user2));
    }

    @Test
    void findAllFollowingUsers_shouldReturnUserFollowsWithFetchedRelations() {
        var follow = em.persist( new UserFollow(user1, user2));
        em.flush();

        List<UserFollow> follows = userFollowRepository.findAllFollowingUsers("Lionel");

        assertEquals(1, follows.size());
        assertEquals("Lionel", follows.get(0).getUser().getUsername());
        assertEquals("Sami", follows.get(0).getEntity().getUsername());
        assertNotNull(follows.get(0).getUser());
        assertNotNull(follows.get(0).getEntity());
    }

    @Test
    void findAllFollowers_shouldReturnUserFollowsWithFetchedRelations() {
        var follow = em.persist( new UserFollow(user1, user3));
        var follow2 = em.persist( new UserFollow(user2, user3));
        em.flush();

        List<UserFollow> followers = userFollowRepository.findAllFollowers("Yann");

        assertEquals(2, followers.size());
        assertTrue(followers.stream().anyMatch(f -> f.getUser().getUsername().equals("Lionel")));
        assertTrue(followers.stream().anyMatch(f -> f.getUser().getUsername().equals("Sami")));
        followers.forEach(f -> {
            assertNotNull(f.getUser());
            assertNotNull(f.getEntity());
        });
    }

    @Test
    void findAllEntityByUser_shouldReturnEmptyListWhenNoFollows() {
        List<User> followedUsers = userFollowRepository.findAllEntityByUser("Lionel");
        assertTrue(followedUsers.isEmpty());
    }

    @Test
    void findAllUsersByEntity_shouldReturnEmptyListWhenNoFollowers() {
        List<User> followers = userFollowRepository.findAllUsersByEntity("Lionel");
        assertTrue(followers.isEmpty());
    }
}