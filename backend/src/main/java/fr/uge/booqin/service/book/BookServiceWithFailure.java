package fr.uge.booqin.service.book;

import fr.uge.booqin.controller.book.BookInfos;
import fr.uge.booqin.hibernate.entity.book.Author;
import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.book.Category;
import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.repository.book.BookRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceUnit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.HashSet;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/// A service for managing books.
@Service
public class BookServiceWithFailure {

    private final BookRepository bookRepository;
    private final CategoryService categoryService;
    private final AuthorService authorService;
    @PersistenceUnit
    private final EntityManagerFactory emf;
    @PersistenceContext
    private final EntityManager em;

    /// Initializes the book service with necessary dependencies.
    ///
    /// @param bookRepository The repository for accessing book data.
    /// @param categoryService the service for managing book categories.
    /// @param authorService the service for handling book authors.
    /// @param emf The entity manager factory.
    /// @param em The entity manager for database interactions.
    public BookServiceWithFailure(BookRepository bookRepository, CategoryService categoryService, AuthorService authorService, EntityManagerFactory emf, EntityManager em) {
        this.bookRepository = Objects.requireNonNull(bookRepository);
        this.categoryService = Objects.requireNonNull(categoryService);
        this.authorService = Objects.requireNonNull(authorService);
        this.emf = Objects.requireNonNull(emf);
        this.em = Objects.requireNonNull(em);
    }

    /// Finds a book by its author and book information, checking both ISBN and a unique combination of attributes.
    ///
    /// @param author The name of the author.
    /// @param bookInfos The book information containing title, publisher, ISBN, and year.
    /// @return An `Optional<Book>` containing the found book if it exists.
    /// @throws NullPointerException If `author` or `bookInfos` is null.
    Optional<Book> findByInfos(String author, BookInfos bookInfos) {
        Objects.requireNonNull(author);
        Objects.requireNonNull(bookInfos);
        if (StringUtils.hasText(bookInfos.isbn())) {
            var bookOpt = bookRepository.findByIsbn(bookInfos.isbn());
            // If false, maybe the similar book don't have an isbn
            if (bookOpt.isPresent()) {
                return bookOpt;
            }
        }
        return bookRepository.findByUniqueCombination(bookInfos.title(), bookInfos.publisher(), author, bookInfos.publishedYear());
    }

    /// Registers a new book and ensures the author's collection is created atomically.
    ///
    /// @param bookInfos The details of the book to register.
    /// @param authorName The name of the book's author (to create his book collection).
    /// @return The newly persisted `Book` entity.
    @Transactional
    public Book registerBook(BookInfos bookInfos, String authorName) {
        var persistedAuthor = authorService.findByNameIgnoreCase(authorName).orElseGet(() -> {
            var author = new Author(authorName);
            em.persist(author);
            // A thread safe way to create an author's collection is to create it at the same time as the author entity.
            // Only one thread is guaranteed to execute this code, as all others will have thrown an exception with the em.persist above
            // (thanks to the unique constraint on the author name).

            // A unique constraint on the title and user_id in the BookCollection entity did not work with H2 during tests,
            // this may be because the user_id is always null in an author collection.
            // @UniqueConstraint(name = "unique_user_collection", columnNames = {"title", "user_id"})
            var collection = new BookCollection(authorName + " books", true, null, new HashSet<>());
            collection.setUser(null);
            em.persist(collection);
            return author;
        });
        var book = new Book(bookInfos.title(), persistedAuthor, bookInfos.description(), bookInfos.isbn(),
                bookInfos.publisher(), bookInfos.publishedYear(), bookInfos.pagesCount(),
                bookInfos.cover());
        em.persist(book);
        var categories = bookInfos.categories().stream()
                .map(category -> categoryService.findByNameIgnoreCase(category).orElseGet(() -> new Category(category)))
                .collect(Collectors.toSet());
        book.addCategories(categories);
        return book;
    }
}
