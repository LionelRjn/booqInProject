package fr.uge.booqin.repository.user;

import fr.uge.booqin.hibernate.entity.book.Author;
import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.book.Category;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.repository.book.CategoryRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.List;
import java.util.Set;
import java.util.stream.StreamSupport;

@DataJpaTest
public class UserRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;
    @Autowired
    private UserRepository userRepository;
    private int i = 0;

    @BeforeEach
    public void setup() {
        userRepository.deleteAll(); // delete all data so we perform tests only on our test users
    }

    private User withUsername(String username) {
        User user = new User();
        user.setUsername(username);
        user.setEmail("temp.mail" + i++ + "@gmail.com");
        user.setFirstname("Loremp ipsum");
        user.setLastname("Loremp ipsum");
        user.setPassword("Loremp ipsum");
        return user;
    }

    private User withEmail(String email) {
        User user = new User();
        user.setUsername("Lorempipsum" + i++);
        user.setEmail(email);
        user.setFirstname("Loremp ipsum");
        user.setLastname("Loremp ipsum");
        user.setPassword("Loremp ipsum");
        return user;
    }

    @Test
    public void findByIdReturnsValidResultTest() {
        var u1 = userRepository.save(withUsername("yann"));
        var u2 = userRepository.save(withUsername("Yann"));
        var u3 = userRepository.save(withUsername("YannLecteur"));
        var u4 = userRepository.save(withUsername("Lionel"));
        var result = userRepository.findById("Yann");
        Assertions.assertTrue(result.isPresent());
        Assertions.assertEquals(u2, result.get());

    }

    @Test
    public void findByIdReturnsEmptyOptionalTest() {
        var u1 = userRepository.save(withUsername("yann"));
        var u2 = userRepository.save(withUsername("Yann"));
        var u3 = userRepository.save(withUsername("YannLecteur"));
        var u4 = userRepository.save(withUsername("Lionel"));
        var result = userRepository.findById("Sami");
        Assertions.assertTrue(result.isEmpty());
    }

    @Test
    public void findByUsernamContainingIgnoreCaseReturnsValidResultTest() {
        var u1 = userRepository.save(withUsername("yann"));
        var u2 = userRepository.save(withUsername("Yann"));
        var u3 = userRepository.save(withUsername("YannLecteur"));
        var u4 = userRepository.save(withUsername("Lecteuryann2"));
        var u5 = userRepository.save(withUsername("Lionel"));
        var u6 = userRepository.save(withUsername("Sami"));
        var result = StreamSupport.stream( userRepository.findByUsernameContainingIgnoreCase("Yann").spliterator(), false).toList();
        Assertions.assertEquals(4, result.size());
        Assertions.assertTrue(result.containsAll(List.of(u1, u2, u3, u4)));

    }

    @Test
    public void findByUsernamContainingIgnoreCaseReturnsEmptyListTest() {
        var u1 = userRepository.save(withUsername("yann"));
        var u2 = userRepository.save(withUsername("Yann"));
        var u3 = userRepository.save(withUsername("YannLecteur"));
        var u4 = userRepository.save(withUsername("Lecteuryann2"));
        var u5 = userRepository.save(withUsername("Lionel"));
        var u6 = userRepository.save(withUsername("Sami"));
        var result = StreamSupport.stream( userRepository.findByUsernameContainingIgnoreCase("Sylvain").spliterator(), false).toList();
        Assertions.assertEquals(0, result.size());

    }


    @Test
    public void findByEmailReturnsValidResultTest() {
        var u1 = userRepository.save(withEmail("yann.eiffel@eiffel.com"));
        var u2 = userRepository.save(withEmail("sami.eiffel@eiffel.com"));
        var u3 = userRepository.save(withEmail("lionel.eiffel@eiffel.com"));
        var u4 = userRepository.save(withEmail("sylvain.eiffel@eiffel.com"));
        var u5 = userRepository.save(withEmail("yann2.eiffel@eiffel.com"));
        var result = userRepository.findByEmail("yann.eiffel@eiffel.com");
        Assertions.assertTrue(result.isPresent());
        Assertions.assertEquals(u1, result.get());

    }

    @Test
    public void findByEmailReturnsEmptyOptionalTest() {
        var u1 = userRepository.save(withEmail("yann.eiffel@eiffel.com"));
        var u2 = userRepository.save(withEmail("sami.eiffel@eiffel.com"));
        var u3 = userRepository.save(withEmail("lionel.eiffel@eiffel.com"));
        var u4 = userRepository.save(withEmail("sylvain.eiffel@eiffel.com"));
        var u5 = userRepository.save(withEmail("yann2.eiffel@eiffel.com"));
        var result = userRepository.findByEmail("yann3.eiffel@eiffel.com");
        Assertions.assertTrue(result.isEmpty());
    }
}
