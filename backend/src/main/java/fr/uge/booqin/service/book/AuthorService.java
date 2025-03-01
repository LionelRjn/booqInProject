package fr.uge.booqin.service.book;

import fr.uge.booqin.hibernate.entity.book.Author;
import fr.uge.booqin.repository.book.AuthorRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceUnit;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
public class AuthorService {
    private final AuthorRepository authorRepository;
    @PersistenceUnit
    private final EntityManagerFactory emf;
    @PersistenceContext
    private final EntityManager em;

    public AuthorService(AuthorRepository authorRepository, EntityManagerFactory emf, EntityManager em) {
        this.authorRepository = Objects.requireNonNull(authorRepository);
        this.emf = Objects.requireNonNull(emf);
        this.em = Objects.requireNonNull(em);
    }

    public Author getOrInsertAuthor(String fullName) {
        return authorRepository.findByNameIgnoreCase(fullName)
                .orElseGet(() -> {
                    var newAuthor = new Author(fullName);
                    em.persist(newAuthor);
                    return newAuthor;
                });
    }
}
