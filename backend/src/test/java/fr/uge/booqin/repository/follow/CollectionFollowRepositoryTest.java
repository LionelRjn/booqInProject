package fr.uge.booqin.repository.follow;

import fr.uge.booqin.hibernate.entity.CompositeKeyUser;
import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.hibernate.entity.follow.CollectionFollow;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.utils.MockCollectionUtils;
import fr.uge.booqin.utils.MockUserUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
public class CollectionFollowRepositoryTest {

    @Autowired
    private TestEntityManager em;

    @Autowired
    private CollectionFollowRepository collectionFollowRepository;

    private User user1;
    private User user2;
    private BookCollection collection1;
    private BookCollection collection2;

    @BeforeEach
    void setUp() {
        user1 = em.persist(MockUserUtils.withUsername("Lionel"));
        user2 = em.persist(MockUserUtils.withUsername("Sami"));
        collection1 = em.persist(MockCollectionUtils.withTitleAndUser("Collection 1", user1));
        collection2 = em.persist(MockCollectionUtils.withTitleAndUser("Collection 2", user2));
        em.flush();
    }

    @Test
    void existsByUserAndEntity_shouldReturnTrueWhenFollowExists() {
        var follow = em.persist(new CollectionFollow(user1, collection1));
        boolean exists = collectionFollowRepository.existsByUserAndEntity(user1, collection1);
        assertTrue(exists);
    }

    @Test
    void existsByUserAndEntity_shouldReturnFalseWhenFollowDoesNotExist() {
        boolean exists = collectionFollowRepository.existsByUserAndEntity(user1, collection1);
        assertFalse(exists);
    }

    @Test
    void findAllEntityByUser_shouldReturnFollowedCollectionsWithFetchedRelations() {
        var follow = em.persist(new CollectionFollow(user1, collection1));
        var follow2 = em.persist(new CollectionFollow(user1, collection2));
        em.flush();

        List<BookCollection> collections = collectionFollowRepository.findAllEntityByUser("Lionel");

        assertEquals(2, collections.size());
        assertTrue(collections.stream().anyMatch(c -> c.getTitle().equals("Collection 1")));
        assertTrue(collections.stream().anyMatch(c -> c.getTitle().equals("Collection 2")));

        collections.forEach(c -> {
            assertNotNull(c.getUser());
            assertNotNull(c.getFollowers());
        });
    }

    @Test
    void findAllFollowingCollections_shouldReturnCollectionFollowsWithFetchedRelations() {
        var follow = em.persist(new CollectionFollow(user1, collection1));
        em.flush();

        List<CollectionFollow> follows = collectionFollowRepository.findAllFollowingCollections("Lionel");

        assertEquals(1, follows.size());
        assertEquals("Lionel", follows.get(0).getUser().getUsername());
        assertEquals("Collection 1", follows.get(0).getEntity().getTitle());
        assertNotNull(follows.get(0).getEntity().getUser());
    }

    @Test
    void findByUserAndEntity_shouldReturnSpecificCollectionFollow() {
        var follow = em.persist(new CollectionFollow(user1, collection1));
        em.flush();

        CollectionFollow result = collectionFollowRepository.findByUserAndEntity("Lionel", collection1);

        assertNotNull(result);
        assertEquals("Lionel", result.getUser().getUsername());
        assertEquals("Collection 1", result.getEntity().getTitle());
    }

    @Test
    void findByUserAndEntity_shouldReturnNullWhenNotFound() {
        CollectionFollow result = collectionFollowRepository.findByUserAndEntity("Lionel", collection1);
        assertNull(result);
    }

    @Test
    void findAllFollowingCollections_shouldReturnEmptyListWhenNoFollows() {
        List<CollectionFollow> follows = collectionFollowRepository.findAllFollowingCollections("Lionel");
        assertTrue(follows.isEmpty());
    }

    @Test
    void findAllEntityByUser_shouldReturnEmptyListWhenNoFollows() {
        List<BookCollection> collections = collectionFollowRepository.findAllEntityByUser("Lionel");
        assertTrue(collections.isEmpty());
    }
}