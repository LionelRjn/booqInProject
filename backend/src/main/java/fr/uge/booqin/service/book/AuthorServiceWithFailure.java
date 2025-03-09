package fr.uge.booqin.service.book;

import fr.uge.booqin.hibernate.entity.book.Author;
import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.repository.book.AuthorRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceUnit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.HashSet;
import java.util.Objects;

@Service
public class AuthorServiceWithFailure {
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
    public AuthorServiceWithFailure(AuthorRepository authorRepository, EntityManagerFactory emf, EntityManager em) {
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
                    // The only thread safe way to create an author's collection is to create it at the same time as the author entity.
                    // Only one thread is guaranteed to execute this code, as all others will have thrown an exception with the em.persist above
                    // (thanks to the unique constraint on the author name).

                    // A unique constraint on the title and user_id in the BookCollection entity did not work with H2 during tests,
                    // this may be because the user_id is always null in an author collection.
                    // @UniqueConstraint(name = "unique_user_collection", columnNames = {"title", "user_id"})
                    var collection = new BookCollection(fullName + " books", true, null, new HashSet<>());
                    collection.setUser(null);
                    em.persist(collection);
                    return newAuthor;
                });
    }

    @Transactional
    public BookCollection insertBookInAuthorCollection(String author, Book book) {
        var collection = authorRepository.findAuthorCollectionFetchBooks(author).orElseThrow(() -> new IllegalStateException("Author collection '" + author + "' should exist"));
        collection.getBooks().add(book);
        return collection;
    }

    @Transactional
    public BookCollection insertBooksInAuthorCollection(String author, Collection<Book> books) {
        var collection = authorRepository.findAuthorCollectionFetchBooks(author).orElseThrow(() -> new IllegalStateException("Author collection '" + author + "' should exist"));
        collection.getBooks().addAll(books);
        return collection;
    }
}
