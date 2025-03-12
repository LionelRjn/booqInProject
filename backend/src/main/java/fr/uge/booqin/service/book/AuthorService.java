package fr.uge.booqin.service.book;

import fr.uge.booqin.hibernate.entity.book.Author;
import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.repository.book.AuthorRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceUnit;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/// A service for managing authors and their book collections.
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
    /// @param authorServiceWithFailure The service handling concurrent insertions.
    /// @param emf The entity manager factory.
    /// @param em The entity manager for database interactions.
    public AuthorService(AuthorRepository authorRepository, AuthorServiceWithFailure authorServiceWithFailure, EntityManagerFactory emf, EntityManager em) {
        this.authorRepository = Objects.requireNonNull(authorRepository);
        this.authorServiceWithFailure = Objects.requireNonNull(authorServiceWithFailure);
        this.emf = Objects.requireNonNull(emf);
        this.em = Objects.requireNonNull(em);
    }

    /// Finds an author by name, ignoring case.
    ///
    /// @param name The name of the author.
    /// @return An `Optional<Author>` containing the author if found.
    public Optional<Author> findByNameIgnoreCase(String name) {
        return authorRepository.findByNameIgnoreCase(name);
    }

    /// Finds the ID of an author's book collection.
    ///
    /// @param author The name of the author.
    /// @return An `Optional<Long>` containing the collection ID if found.
    @Transactional
    public Optional<Long> findAuthorCollectionId(String author) {
        return authorRepository.findAuthorCollectionId(author);
    }

    public Optional<BookCollection> findAuthorCollection(String author) {
        return authorRepository.findAuthorCollection(author);
    }

    /// Inserts a book into an author's book collection, retrying in case of concurrent updates.
    ///
    /// @param author The name of the author.
    /// @param book The book to insert.
    /// @return The updated `BookCollection` after the book is inserted..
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

    /// Inserts multiple books into an author's book collection, retrying in case of concurrent updates.
    ///
    /// @param author The name of the author.
    /// @param books The books to insert.
    /// @return The updated `BookCollection` after all books are inserted..
    public BookCollection insertBooksInAuthorCollection(String author, List<Book> books) {
        books.forEach(book -> Objects.requireNonNull(book.getId()));
        while (true) {
            try {
                return authorServiceWithFailure.insertBooksInAuthorCollection(author, books);
            } catch (OptimisticLockingFailureException e) {
                continue;
            }
        }
    }
}
