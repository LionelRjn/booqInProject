package fr.uge.booqin.service.book;

import fr.uge.booqin.controller.book.BookInfos;
import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.model.search.Search;
import fr.uge.booqin.repository.book.BookRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

/// A service for managing books, including searching, registering, and retrieving books.
@Service
public class BookService {
    private static final Logger LOGGER = LoggerFactory.getLogger(BookService.class);
    private final BookRepository bookRepository;
    private final BookServiceWithFailure bookServiceWithFailure;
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
    public BookService(
            BookRepository bookRepository,
            BookServiceWithFailure bookServiceWithFailure,
            CategoryService categoryService,
            AuthorService authorService,
            EntityManagerFactory emf,
            EntityManager em) {
        this.bookRepository = Objects.requireNonNull(bookRepository);
        this.bookServiceWithFailure = Objects.requireNonNull(bookServiceWithFailure);
        this.categoryService = Objects.requireNonNull(categoryService);
        this.authorService = Objects.requireNonNull(authorService);
        this.emf = Objects.requireNonNull(emf);
        this.em = Objects.requireNonNull(em);
    }

    /// Finds a book by its ISBN or by its unique combination of title, publisher, author and published year.
    ///
    /// @param bookInfos The book information to search for.
    /// @return An `Optional<Book>` containing the found book, if any.
    public Optional<Book> findByInfos(BookInfos bookInfos) {
        return bookServiceWithFailure.findByInfos(bookInfos.author(), bookInfos);
    }

    /// Retrieves a book by its ID, ensuring categories and author are fetched.
    ///
    /// @param id The ID of the book to retrieve.
    /// @return An `Optional<Book>` containing the book if found.
    @Transactional
    public Optional<Book> findById(long id) {
        return bookRepository.findById(id);
    }

    /// Persists a new book in the database, ensuring author and categories exist or are created.
    ///
    /// @param bookInfos The book information to register.
    /// @return The newly registered {@link Book} entity.
    public Book registerBook(BookInfos bookInfos) {
        Objects.requireNonNull(bookInfos);
        authorService.getOrInsertAuthor(bookInfos.author());
        categoryService.registerCategoriesByName(bookInfos.categories());
        try {
            var book = bookServiceWithFailure.registerBook(bookInfos);
            authorService.insertBookInAuthorCollection(bookInfos.author(), book);
            bookInfos.categories().forEach(category -> categoryService.insertBookInCategory(category, book));
            return book;
        } catch (DataIntegrityViolationException e) {
            return findByInfos(bookInfos).orElseThrow();
        }
    }

    /// Registers multiple books for a given author if they are not already registered.
    ///
    /// @param author The name of the author.
    /// @param bookInfosList The list of books to register.
    /// @return The list of books successfully registered.
    /// @throws NullPointerException If `author` or `bookInfosList` is null.
    public List<Book> registerBooksByAuthorIfNotExists(String author, List<BookInfos> bookInfosList) {
        Objects.requireNonNull(author);
        Objects.requireNonNull(bookInfosList);
        var registered =  new ArrayList<Book>(bookInfosList.size());
        authorService.getOrInsertAuthor(author);
        for (var bookInfos : bookInfosList) {
            LOGGER.info("Book: {} | {} | {} | {}", bookInfos.title(), author, bookInfos.publisher(), bookInfos.publishedYear());
            if (findByInfos(bookInfos).isPresent()) {
                LOGGER.info("status: already registered (findByInfos)");
                continue;
            }
            categoryService.registerCategoriesByName(bookInfos.categories());
            try {
                var book = bookServiceWithFailure.registerBook(bookInfos);
                bookInfos.categories().forEach(category -> categoryService.insertBookInCategory(category, book));
                registered.add(book);
                LOGGER.info("status: persisted");
            } catch (DataIntegrityViolationException e) {
                LOGGER.info("status: already registered (DataIntegrityViolationException)");
            }
        }
        authorService.insertBooksInAuthorCollection(author, registered);
        return registered;
    }

    /***
     * @param search Search
     * @return Corresponding collection of Book based on the search criteria and content
     */
    @Transactional
    public List<Book> search(Search search) {
        return switch (search.criteria()) {
            case ALL, BOOKS -> bookRepository.findByGlobalSearch(search.content());
            case USERS, COLLECTIONS -> List.of();
            case AUTHORS -> bookRepository.findByAuthor_NameContainingIgnoreCase(search.content());
            case CATEGORIES -> {
                var cat = categoryService.findByNameIgnoreCase(search.content());
                yield cat.isEmpty() ? List.of() : bookRepository.findByCategoriesIsContaining(cat.get());
            }
        };
    }

    /// Retrieves all books that were inserted in the last 30 days.
    ///
    /// @return A set of books inserted in the last 30 days.
    @Transactional
    public Set<Book> findAllInsertedInLast30Days() {
        var dateThreshold = LocalDateTime.now().minusDays(30);
        return bookRepository.findAllInsertedOnOrAfterDate(dateThreshold);
    }
}
