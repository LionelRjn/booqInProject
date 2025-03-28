package fr.uge.booqin.repository.book;

import static org.junit.jupiter.api.Assertions.*;

import fr.uge.booqin.hibernate.entity.CompositeKeyUser;
import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.book.WaitingListEntry;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.utils.MockBookUtils;
import fr.uge.booqin.utils.MockUserUtils;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.Optional;

@DataJpaTest
public class WaitingListRepositoryTest {

    @Autowired
    private WaitingListRepository waitingListRepository;

    @Autowired
    private EntityManager entityManager;

    private Book book;
    private User user;
    private WaitingListEntry entry;

    @BeforeEach
    void setUp() {
        book = MockBookUtils.fromName("Test Book");
        user = MockUserUtils.withUsername("testuser");

        entityManager.persist(user);
        entityManager.persist(book);

        entry = new WaitingListEntry(user, book);
        entityManager.persist(entry);
    }

    @Test
    void testFindByEntityAndUserFound() {
        var result = waitingListRepository.findByEntityAndUser(book.getId(), user.getUsername());

        assertTrue(result.isPresent());
        assertEquals(user.getUsername(), result.get().getUser().getUsername());
        assertEquals(book.getId(), result.get().getEntity().getId());
    }

    @Test
    void testFindByEntityAndUser_NotFound() {
        var result = waitingListRepository.findByEntityAndUser(999L, "unknownuser");

        assertTrue(result.isEmpty());
    }
}
