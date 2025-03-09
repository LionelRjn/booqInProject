package fr.uge.booqin.service.book;

import static org.junit.jupiter.api.Assertions.*;

import java.util.*;
import java.util.stream.IntStream;

import fr.uge.booqin.hibernate.entity.book.Author;
import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.utils.MockBookUtils;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.test.annotation.DirtiesContext;

@DataJpaTest
@Import({AuthorService.class, AuthorServiceWithFailure.class})
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
public class AuthorServiceTest {

    @Autowired
    private AuthorService authorService;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    public void testGetOrInsertAuthorShouldInsertWhenNotFound() {
        var authorName = "J.K. Rowling";
        var author = authorService.getOrInsertAuthor(authorName);

        assertNotNull(author);
        assertEquals(authorName, author.getName());

        var persistedAuthor = entityManager.find(Author.class, author.getId());
        assertNotNull(persistedAuthor);
        assertEquals(authorName, persistedAuthor.getName());
    }

    @Test
    public void testGetOrInsertAuthorShouldReturnExistingAuthor() {
        var authorName = "George Orwell";
        var existingAuthor = new Author(authorName);
        entityManager.persist(existingAuthor);
        
        var foundAuthor = authorService.getOrInsertAuthor(authorName);
        
        assertNotNull(foundAuthor);
        assertEquals(existingAuthor.getId(), foundAuthor.getId());
    }

    @Test
    public void testConcurrentGetOrInsertAuthorShouldReturnExistingAuthor() throws InterruptedException {
        var authorName = "George Orwell";
        var numThreads = 10;
        var threads = new ArrayList<Thread>(numThreads);
        IntStream.range(0, numThreads).forEach(i -> {
            var thread = new Thread(() -> authorService.getOrInsertAuthor(authorName));
            thread.start();
            threads.add(thread);
        });
        for (var thread : threads) {
            thread.join();
        }
        Assertions.assertEquals(authorName, authorService.getOrInsertAuthor(authorName).getName());
    }

    @Test
    public void findAuthorCollectionFetchBooksShouldReturnNewCollection() {
        var authorName = "George Orwell";
        authorService.getOrInsertAuthor(authorName);
        var result = authorService.getAuthorCollection(authorName).orElseThrow();
        Assertions.assertNotNull(result);
        Assertions.assertNull(result.getUser());
        Assertions.assertEquals(authorName + " books", result.getTitle());
        Assertions.assertEquals(new HashSet<Book>(), result.getBooks());
        Assertions.assertTrue(result.isVisible());
    }

    @Test
    public void concurrentAuthorInsertionShouldReturnOneCollection() throws InterruptedException {
        var authorName = "George Orwell";
        var numThreads = 10;
        var threads = new ArrayList<Thread>(numThreads);
        IntStream.range(0, numThreads).forEach(i -> {
            var thread = new Thread(() -> authorService.getOrInsertAuthor(authorName));
            thread.start();
            threads.add(thread);
        });
        for (var thread : threads) {
            thread.join();
        }
        var result = authorService.getAuthorCollection(authorName).orElseThrow();
        Assertions.assertNotNull(result);
        Assertions.assertNull(result.getUser());
        Assertions.assertEquals(authorName + " books", result.getTitle());
        Assertions.assertEquals(new HashSet<Book>(), result.getBooks());
        Assertions.assertTrue(result.isVisible());
    }

    @Test
    public void findAuthorCollectionFetchBooksShouldReturnExistingCollection() {
        var persistedBook = entityManager.persist(MockBookUtils.fromName("Super Book"));
        var persistedCollection = entityManager.persist(new BookCollection("George Orwell books", true, null, Set.of(persistedBook)));
        var result = authorService.getAuthorCollection("George Orwell").orElseThrow();
        Assertions.assertNotNull(result);
        Assertions.assertNotNull(result.getId());
        Assertions.assertNull(result.getUser());
        Assertions.assertEquals(persistedCollection.getId(), result.getId());
        Assertions.assertEquals(persistedCollection.getTitle(), result.getTitle());
        Assertions.assertEquals(persistedCollection.getBooks(), result.getBooks());
        Assertions.assertTrue(result.isVisible());
    }

    @Test
    public void findAuthorCollectionIdShouldReturnId() {
        var collection = new BookCollection("George Orwell books", true, null, Set.of());
        entityManager.persist(collection);
        var result = authorService.findAuthorCollectionId("George Orwell");
        Assertions.assertFalse(result.isEmpty());
        Assertions.assertEquals(1L, result.orElseThrow());
    }

    @Test
    public void findAuthorCollectionIdShouldReturnEmpty() {
        var result = authorService.findAuthorCollectionId("George Orwell");
        Assertions.assertTrue(result.isEmpty());
    }
}