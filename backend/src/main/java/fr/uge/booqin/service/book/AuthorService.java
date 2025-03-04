package fr.uge.booqin.service.book;

import fr.uge.booqin.hibernate.entity.book.Author;
import fr.uge.booqin.model.search.Search;
import fr.uge.booqin.repository.book.AuthorRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceUnit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/// A service for managing authors, including retrieving and inserting new authors.
///
/// @see AuthorRepository
/// @see Author
@Service
public class AuthorService {
    private final AuthorRepository authorRepository;
    @PersistenceUnit
    private final EntityManagerFactory emf;
    @PersistenceContext
    private final EntityManager em;

    /// Initializes the author service with necessary dependencies.
    ///
    /// @param authorRepository The repository for author management.
    /// @param emf The entity manager factory.
    /// @param em The entity manager for database interactions.
    public AuthorService(AuthorRepository authorRepository, EntityManagerFactory emf, EntityManager em) {
        this.authorRepository = Objects.requireNonNull(authorRepository);
        this.emf = Objects.requireNonNull(emf);
        this.em = Objects.requireNonNull(em);
    }

    /// Retrieves an existing author by name or inserts a new one if not found.
    ///
    /// @param fullName The full name of the author.
    /// @return The existing or newly created `Author` entity.
    @Transactional
    public Author getOrInsertAuthor(String fullName) {
        return authorRepository.findByNameIgnoreCase(fullName)
                .orElseGet(() -> {
                    var newAuthor = new Author(fullName);
                    em.persist(newAuthor);
                    return newAuthor;
                });
    }

    @Transactional
    public Optional<Author> findByIdFetchBooks(long id) {
        return authorRepository.findByIdFetchBooks(id);
    }

    public List<Author> search(Search search) {
        return switch (search.criteria()) {
            case ALL, AUTHORS, COLLECTIONS -> authorRepository.findByNameContainingIgnoreCase(search.content());
            case CATEGORIES, BOOKS, USERS -> List.of();
        };
    }
}
