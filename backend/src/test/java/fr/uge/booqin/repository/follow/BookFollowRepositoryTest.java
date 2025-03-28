package fr.uge.booqin.repository.follow;

import fr.uge.booqin.hibernate.entity.CompositeKeyUser;
import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.follow.BookFollow;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.utils.MockBookUtils;
import fr.uge.booqin.utils.MockUserUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
public class BookFollowRepositoryTest {

    @Autowired
    private TestEntityManager em;

    @Autowired
    private BookFollowRepository bookFollowRepository;

    @Test
    void existsByUserAndEntityId_shouldReturnTrueWhenFollowExists() {
        var user = em.persist(MockUserUtils.withUsername("Lionel"));
        var book = em.persist(MockBookUtils.fromName("Java"));
        var follow = em.persist(new BookFollow(user, book));
        em.flush();

        boolean exists = bookFollowRepository.existsByUserAndEntityId(user, book.getId());

        assertTrue(exists);
    }

    @Test
    void findAllEntityByUser_shouldReturnFollowedBooksWithFetchedRelations() {
        var user = em.persist(MockUserUtils.withUsername("Lionel"));
        var book = em.persist(MockBookUtils.fromName("Java"));
        var book2 = em.persist(MockBookUtils.fromName("C#"));
        var follow = em.persist(new BookFollow(user, book));
        var follow2 = em.persist(new BookFollow(user, book2));

        em.flush();

        List<Book> books = bookFollowRepository.findAllEntityByUser("Lionel");

        assertEquals(2, books.size());
        assertTrue(books.stream().anyMatch(b -> b.getId().equals(book.getId())));
        assertTrue(books.stream().anyMatch(b -> b.getId().equals(book2.getId())));
    }

    @Test
    void findAllFollowingBooks_shouldReturnBookFollowsWithFetchedRelations() {
        var user = em.persist(MockUserUtils.withUsername("Lionel"));
        var book = em.persist(MockBookUtils.fromName("Java"));
        var follow = em.persist(new BookFollow(user, book));
        em.flush();

        List<BookFollow> follows = bookFollowRepository.findAllFollowingBooks("Lionel");

        assertEquals(1, follows.size());
        assertEquals(user.getUsername(), follows.get(0).getUser().getUsername());
        assertEquals(book.getId(), follows.get(0).getEntity().getId());
    }

    @Test
    void findByUserAndEntity_shouldReturnSpecificBookFollow() {
        var user = em.persist(MockUserUtils.withUsername("Lionel"));
        var book = em.persist(MockBookUtils.fromName("Java"));
        var follow = em.persist(new BookFollow(user, book));
        em.flush();

        BookFollow result = bookFollowRepository.findByUserAndEntity("Lionel", book);

        assertNotNull(result);
        assertEquals(user.getUsername(), result.getUser().getUsername());
        assertEquals(book.getId(), result.getEntity().getId());
    }

    @Test
    void findAllByEntity_shouldReturnAllFollowersForBook() {
        var user = em.persist(MockUserUtils.withUsername("Lionel"));
        var user2 = em.persist(MockUserUtils.withUsername("Sami"));
        var book = em.persist(MockBookUtils.fromName("Java"));
        var follow = em.persist(new BookFollow(user, book));
        var follow2 = em.persist(new BookFollow(user2, book));

        em.flush();

        List<BookFollow> followers = bookFollowRepository.findAllByEntity(book);

        assertEquals(2, followers.size());
        assertTrue(followers.stream().anyMatch(f -> f.getUser().getUsername().equals(user.getUsername())));
        assertTrue(followers.stream().anyMatch(f -> f.getUser().getUsername().equals(user2.getUsername())));
    }
}