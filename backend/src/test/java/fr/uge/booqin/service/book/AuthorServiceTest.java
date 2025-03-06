package fr.uge.booqin.service.book;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Optional;

import fr.uge.booqin.hibernate.entity.book.Author;
import fr.uge.booqin.repository.book.AuthorRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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
}