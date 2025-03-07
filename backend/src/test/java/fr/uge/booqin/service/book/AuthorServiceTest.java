package fr.uge.booqin.service.book;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import fr.uge.booqin.hibernate.entity.book.Author;
import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.repository.book.AuthorRepository;
import fr.uge.booqin.utils.MockBookUtils;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@DataJpaTest
@Import({AuthorService.class})
class AuthorServiceTest {

    @Autowired
    private AuthorService authorService;

    @Autowired
    private TestEntityManager entityManager;


    @Test
    void testGetOrInsertAuthorShouldInsertWhenNotFound() {
        var authorName = "J.K. Rowling";
        var author = authorService.getOrInsertAuthor(authorName);

        assertNotNull(author);
        assertEquals(authorName, author.getName());

        var persistedAuthor = entityManager.find(Author.class, author.getId());
        assertNotNull(persistedAuthor);
        assertEquals(authorName, persistedAuthor.getName());
    }

    @Test
    void testGetOrInsertAuthorShouldReturnExistingAuthor() {
        var authorName = "George Orwell";
        var existingAuthor = new Author(authorName);
        entityManager.persist(existingAuthor);
        entityManager.flush();
        
        var foundAuthor = authorService.getOrInsertAuthor(authorName);
        
        assertNotNull(foundAuthor);
        assertEquals(existingAuthor.getId(), foundAuthor.getId());
    }

    @Test
    public void findAuthorCollectionFetchBooksShouldReturnNewCollection() {
        var authorName = "George Orwell";
        var result = authorService.getOrInsertAuthorCollection(authorName);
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
        var result = authorService.getOrInsertAuthorCollection("George Orwell");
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