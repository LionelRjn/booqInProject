package fr.uge.booqin.repository.user;

import fr.uge.booqin.utils.MockCollectionUtils;
import fr.uge.booqin.utils.MockUserUtils;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.List;
import java.util.Set;

@DataJpaTest
public class UserRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;
    @Autowired
    private UserRepository userRepository;

    @Test
    public void findByIdReturnsValidResultTest() {
        var u1 = userRepository.save(MockUserUtils.withUsername("yann"));
        var u2 = userRepository.save(MockUserUtils.withUsername("Yann"));
        var u3 = userRepository.save(MockUserUtils.withUsername("YannLecteur"));
        var u4 = userRepository.save(MockUserUtils.withUsername("Lionel"));
        var result = userRepository.findById(u2.getId());
        Assertions.assertTrue(result.isPresent());
        Assertions.assertEquals(u2, result.get());

    }

    @Test
    public void findByIdReturnsEmptyOptionalTest() {
        var u1 = userRepository.save(MockUserUtils.withUsername("yann"));
        var u2 = userRepository.save(MockUserUtils.withUsername("Yann"));
        var u3 = userRepository.save(MockUserUtils.withUsername("YannLecteur"));
        var u4 = userRepository.save(MockUserUtils.withUsername("Lionel"));
        var result = userRepository.findById(12L);
        Assertions.assertTrue(result.isEmpty());
    }

    @Test
    public void findByUsernameContainingIgnoreCaseReturnsValidResultTest() {
        var u1 = userRepository.save(MockUserUtils.withUsername("yann"));
        var u2 = userRepository.save(MockUserUtils.withUsername("Yann"));
        var u3 = userRepository.save(MockUserUtils.withUsername("YannLecteur"));
        var u4 = userRepository.save(MockUserUtils.withUsername("Lecteuryann2"));
        var u5 = userRepository.save(MockUserUtils.withUsername("Lionel"));
        var u6 = userRepository.save(MockUserUtils.withUsername("Sami"));
        var result = userRepository.findByUsernameContainingIgnoreCase("Yann");
        Assertions.assertEquals(4, result.size());
        Assertions.assertTrue(result.containsAll(List.of(u1, u2, u3, u4)));

    }

    @Test
    public void findByUsernameContainingIgnoreCaseReturnsEmptyListTest() {
        var u1 = userRepository.save(MockUserUtils.withUsername("yann"));
        var u2 = userRepository.save(MockUserUtils.withUsername("Yann"));
        var u3 = userRepository.save(MockUserUtils.withUsername("YannLecteur"));
        var u4 = userRepository.save(MockUserUtils.withUsername("Lecteuryann2"));
        var u5 = userRepository.save(MockUserUtils.withUsername("Lionel"));
        var u6 = userRepository.save(MockUserUtils.withUsername("Sami"));
        var result = userRepository.findByUsernameContainingIgnoreCase("Sylvain");
        Assertions.assertEquals(0, result.size());

    }


    @Test
    public void findByEmailReturnsValidResultTest() {
        var u1 = userRepository.save(MockUserUtils.withEmail("yann.eiffel@eiffel.com"));
        var u2 = userRepository.save(MockUserUtils.withEmail("sami.eiffel@eiffel.com"));
        var u3 = userRepository.save(MockUserUtils.withEmail("lionel.eiffel@eiffel.com"));
        var u4 = userRepository.save(MockUserUtils.withEmail("sylvain.eiffel@eiffel.com"));
        var u5 = userRepository.save(MockUserUtils.withEmail("yann2.eiffel@eiffel.com"));
        var result = userRepository.findByEmail("yann.eiffel@eiffel.com");
        Assertions.assertTrue(result.isPresent());
        Assertions.assertEquals(u1, result.get());

    }

    @Test
    public void findByEmailReturnsEmptyOptionalTest() {
        var u1 = userRepository.save(MockUserUtils.withEmail("yann.eiffel@eiffel.com"));
        var u2 = userRepository.save(MockUserUtils.withEmail("sami.eiffel@eiffel.com"));
        var u3 = userRepository.save(MockUserUtils.withEmail("lionel.eiffel@eiffel.com"));
        var u4 = userRepository.save(MockUserUtils.withEmail("sylvain.eiffel@eiffel.com"));
        var u5 = userRepository.save(MockUserUtils.withEmail("yann2.eiffel@eiffel.com"));
        var result = userRepository.findByEmail("yann3.eiffel@eiffel.com");
        Assertions.assertTrue(result.isEmpty());
    }

    @Test
    public void findByIdFetchCollectionsReturnsValidResultTest() {
        var user = MockUserUtils.withUsername("testUser");
        var c1 = MockCollectionUtils.withTitleAndUser("Collection 1", user);
        var c2 = MockCollectionUtils.withTitleAndUser("Collection 2", user);
        user.setCollections(List.of(c1, c2));
        userRepository.save(user);

        var result = userRepository.findByIdFetchCollections("testUser");
        Assertions.assertTrue(result.isPresent());
        Assertions.assertEquals(user, result.get());
        Assertions.assertTrue(result.get().getCollections().containsAll(Set.of(c1, c2)));
    }
}
