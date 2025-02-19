package fr.uge.booqin.repository.book;

import fr.uge.booqin.hibernate.entity.book.Author;
import fr.uge.booqin.repository.book.AuthorRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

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
}
