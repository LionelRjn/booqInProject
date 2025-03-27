package fr.uge.booqin.service.book;

import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.repository.book.AuthorRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceUnit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

/// A service for managing authors and their book collections.
@Service
public class AuthorServiceWithFailure {
    private final AuthorRepository authorRepository;
    @PersistenceUnit
    private final EntityManagerFactory emf;
    @PersistenceContext
    private final EntityManager em;

    /// Initializes the service with necessary dependencies.
    ///
    /// @param authorRepository The repository for author management.
    /// @param emf The entity manager factory.
    /// @param em The entity manager for database interactions.
    public AuthorServiceWithFailure(AuthorRepository authorRepository, EntityManagerFactory emf, EntityManager em) {
        this.authorRepository = Objects.requireNonNull(authorRepository);
        this.emf = Objects.requireNonNull(emf);
        this.em = Objects.requireNonNull(em);
    }

    /// Inserts a book into an author's collection, ensuring the collection exists.
    ///
    /// @param author The author's name.
    /// @param book The book to insert.
    /// @return The updated `BookCollection` after the book is inserted.
    /// @throws IllegalStateException If the author's collection is not found.
    @Transactional
    public BookCollection insertBookInAuthorCollection(String author, Book book) {
        var collection = authorRepository.findAuthorCollection(author).orElseThrow(() -> new IllegalArgumentException("Author collection '" + author + "' should exist"));
        collection.addBook(book);
        return collection;
    }

    /// Inserts multiple books into an author's collection, ensuring the collection exists.
    ///
    /// @param author The author's name.
    /// @param books The books to insert.
    /// @return The updated `BookCollection` after all books are inserted.
    /// @throws IllegalStateException If the author's collection is not found.
    @Transactional
    public BookCollection insertBooksInAuthorCollection(String author, List<Book> books) {
        var collection = authorRepository.findAuthorCollection(author).orElseThrow(() -> new IllegalArgumentException("Author collection '" + author + "' should exist"));
        collection.addBooks(books);
        return collection;
    }
}
