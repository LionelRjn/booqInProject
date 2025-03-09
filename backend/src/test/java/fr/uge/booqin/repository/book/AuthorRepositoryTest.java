package fr.uge.booqin.repository.book;

import fr.uge.booqin.hibernate.entity.book.Author;
import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.HashSet;

@DataJpaTest
public class AuthorRepositoryTest {

    @Autowired
    private AuthorRepository authorRepository;

    @Autowired
    private EntityManager em;

    private Author savedAuthor;

    @BeforeEach
    public void setUp() {
        var author = new Author("Craig Walls");
        em.persist(author);
        savedAuthor = author;
        var collection = new BookCollection("Craig Walls books", true, null, new HashSet<>());
        collection.setUser(null);
        em.persist(collection);
    }

    @Test
    public void shouldFindAuthorByNameIgnoreCase() {
        var foundAuthor = authorRepository.findByNameIgnoreCase("craig walls");

        Assertions.assertTrue(foundAuthor.isPresent());
        Assertions.assertEquals(savedAuthor.getName(), foundAuthor.orElseThrow().getName());
    }

    @Test
    public void shouldReturnEmptyWhenAuthorDoesNotExist() {
        var foundAuthor = authorRepository.findByNameIgnoreCase("Unknown Author");

        Assertions.assertTrue(foundAuthor.isEmpty());
    }

    @Test
    public void shouldFindAuthorCollectionFetchBooks() {
        var foundAuthorCollection = authorRepository.findAuthorCollectionFetchBooks(savedAuthor.getName());
        Assertions.assertTrue(foundAuthorCollection.isPresent());
        Assertions.assertNull(foundAuthorCollection.orElseThrow().getUser());
        Assertions.assertNotNull(foundAuthorCollection.orElseThrow().getBooks());
    }

    @Test
    public void shouldReturnEmptyCollectionWhenAuthorDoesNotExist() {
        var foundAuthorCollection = authorRepository.findAuthorCollectionFetchBooks("Unknown Author");
        Assertions.assertTrue(foundAuthorCollection.isEmpty());
    }

    @Test
    public void shouldFindAuthorCollectionId() {
        var collectionId = authorRepository.findAuthorCollectionId(savedAuthor.getName());
        Assertions.assertTrue(collectionId.isPresent());
        Assertions.assertEquals(savedAuthor.getId(), collectionId.orElseThrow());
    }

    @Test
    public void shouldReturnEmptyIdWhenAuthorDoesNotExist() {
        var collectionId = authorRepository.findAuthorCollectionId("Unknown Author");
        Assertions.assertTrue(collectionId.isEmpty());
    }
}
