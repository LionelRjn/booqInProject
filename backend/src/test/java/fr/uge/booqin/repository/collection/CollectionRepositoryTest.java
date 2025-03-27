package fr.uge.booqin.repository.collection;

import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.repository.user.UserRepository;
import fr.uge.booqin.utils.MockCollectionUtils;
import fr.uge.booqin.utils.MockUserUtils;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@DataJpaTest
public class CollectionRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;
    @Autowired
    private CollectionRepository collectionRepository;
    @Autowired
    private UserRepository userRepository;

    @Test
    public void findByTitleContainingIgnoreCaseReturnsValidResultTest() {
        var c1 = collectionRepository.save(MockCollectionUtils.publicCollectionWithTitle("Harry Potter"));
        var c2 = collectionRepository.save(MockCollectionUtils.privateCollectionWithTitle("Les aventures de Harry potter vol.4"));
        var c3 = collectionRepository.save(MockCollectionUtils.publicCollectionWithTitle("Hunger Games"));
        var result = collectionRepository.findByTitleContainingIgnoreCase("Harry Potter");
        Assertions.assertEquals(2, result.size());
        Assertions.assertTrue(result.containsAll(List.of(c1, c2)));
    }

    @Test
    public void findByTitleContainingIgnoreCaseAndVisibleTrueReturnsValidResultTest() {
        var c1 = collectionRepository.save(MockCollectionUtils.publicCollectionWithTitle("Harry Potter"));
        var c2 = collectionRepository.save(MockCollectionUtils.publicCollectionWithTitle("Les aventures de Harry potter vol.4"));
        var c3 = collectionRepository.save(MockCollectionUtils.publicCollectionWithTitle("Hunger Games"));
        var result = collectionRepository.findByTitleContainingIgnoreCaseAndVisibleTrue("Harry Potter");
        Assertions.assertEquals(2, result.size());
        Assertions.assertTrue(result.containsAll(List.of(c1, c2)));
    }

    @Test
    public void findByTitleContainingIgnoreCaseAndVisibleTrueReturnsOnlyVisibleResultTest() {
        var c1 = collectionRepository.save(MockCollectionUtils.publicCollectionWithTitle("Harry Potter"));
        var c2 = collectionRepository.save(MockCollectionUtils.publicCollectionWithTitle("Les aventures de Harry potter vol.4"));
        var c3 = collectionRepository.save(MockCollectionUtils.privateCollectionWithTitle("Yann private collection about Harry Potter"));
        var result = collectionRepository.findByTitleContainingIgnoreCaseAndVisibleTrue("Harry Potter");
        Assertions.assertEquals(2, result.size());
        Assertions.assertTrue(result.containsAll(List.of(c1, c2)));
    }

    @Test
    public void findAllByUserUsernameReturnsValidResultTest() {
        var user = MockUserUtils.withUsername("testUser");
        var c1 = MockCollectionUtils.withTitleAndUser("Collection 1", user);
        var c2 = MockCollectionUtils.withTitleAndUser("Collection 2", user);
        user.setCollections(List.of(c1, c2));
        userRepository.save(user);

        var result = collectionRepository.findAllByUserUsername("testUser");
        Assertions.assertEquals(2, result.size());
        Assertions.assertTrue(result.containsAll(Set.of(c1, c2)));
    }

    @Test
    public void findByIdReturnsValidResultTest() {
        var user = MockUserUtils.withUsername("testUser");
        var c1 = MockCollectionUtils.withTitleAndUser("Collection 1", user);
        user.setCollections(List.of(c1));
        userRepository.save(user);

        var result = collectionRepository.findById(c1.getId());
        Assertions.assertTrue(result.isPresent());
        Assertions.assertEquals(c1, result.get());
        Assertions.assertEquals(user, result.get().getUser());
    }
}
