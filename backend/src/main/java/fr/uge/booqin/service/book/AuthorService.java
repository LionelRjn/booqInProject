package fr.uge.booqin.service.book;

import fr.uge.booqin.hibernate.entity.book.Author;
import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.repository.book.AuthorRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceUnit;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/// A service for managing authors, including retrieving and inserting new authors.
///
/// @see AuthorRepository
/// @see Author
@Service
public class AuthorService {
    private final AuthorRepository authorRepository;
    private final AuthorServiceWithFailure authorServiceWithFailure;
    @PersistenceUnit
    private final EntityManagerFactory emf;
    @PersistenceContext
    private final EntityManager em;

    /// Initializes the author service with necessary dependencies.
    ///
    /// @param authorRepository The repository for author management.
    /// @param emf The entity manager factory.
    /// @param em The entity manager for database interactions.
    public AuthorService(AuthorRepository authorRepository, AuthorServiceWithFailure authorServiceWithFailure, EntityManagerFactory emf, EntityManager em) {
        this.authorRepository = Objects.requireNonNull(authorRepository);
        this.authorServiceWithFailure = Objects.requireNonNull(authorServiceWithFailure);
        this.emf = Objects.requireNonNull(emf);
        this.em = Objects.requireNonNull(em);
    }

    /// Retrieves an existing author by name or inserts a new one, retrying in case of `DataIntegrityViolationException`.
    ///
    /// @param fullName The full name of the author.
    /// @return The found or newly created `Author` entity.
    public Author getOrInsertAuthor(String fullName) {
        while (true) {
            try {
                return authorServiceWithFailure.getOrInsertAuthor(fullName);
            } catch (DataIntegrityViolationException e) {
                continue;
            }
        }
    }

    /// Retrieves an author's book collection.
    ///
    /// @param author The name of the author.
    /// @return The found or newly created `BookCollection`.
    @Transactional
    public Optional<BookCollection> getAuthorCollection(String author) {
        // An author collection is only created at the same time as the author entity.
        return authorRepository.findAuthorCollectionFetchBooks(author);
    }

    /// Finds the ID of an author's book collection.
    ///
    /// @param author The name of the author.
    /// @return An `Optional<Long>` containing the collection ID if found.
    @Transactional
    public Optional<Long> findAuthorCollectionId(String author) {
        return authorRepository.findAuthorCollectionId(author);
    }

    public BookCollection insertBookInAuthorCollection(String author, Book book) {
        Objects.requireNonNull(book.getId());
        while (true) {
            try {
                return authorServiceWithFailure.insertBookInAuthorCollection(author, book);
            } catch (OptimisticLockingFailureException e) {
                continue;
            }
        }
    }

    public BookCollection insertBooksInAuthorCollection(String author, Collection<Book> books) {
        while (true) {
            try {
                return authorServiceWithFailure.insertBooksInAuthorCollection(author, books);
            } catch (OptimisticLockingFailureException e) {
                continue;
            }
        }
    }
}
