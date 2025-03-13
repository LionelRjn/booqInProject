package fr.uge.booqin.service.book;

import fr.uge.booqin.controller.book.BookInfos;
import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.model.book.BookDetailsDTO;
import fr.uge.booqin.model.search.Search;
import fr.uge.booqin.repository.book.BookRepository;
import fr.uge.booqin.rest.book.BookNotFoundException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/// A service for managing books, including searching, registering, and retrieving books.
///
/// @see BookRepository
/// @see Book
@Service
public class BookService {
    private static final Logger LOGGER = LoggerFactory.getLogger(BookService.class);

    private final BookRepository bookRepository;
    private final CategoryService categoryService;
    private final AuthorService authorService;
    @PersistenceUnit
    private final EntityManagerFactory emf;
    @PersistenceContext
    private final EntityManager em;
    private final LoanableBookService loanableBookService;

    /// Initializes the book service with necessary dependencies.
    ///
    /// @param bookRepository The repository for accessing book data.
    /// @param categoryService the service for managing book categories.
    /// @param authorService the service for handling book authors.
    /// @param emf The entity manager factory.
    /// @param em The entity manager for database interactions.
    public BookService(BookRepository bookRepository, CategoryService categoryService, AuthorService authorService, EntityManagerFactory emf, EntityManager em, LoanableBookService loanableBookService) {
        this.bookRepository = Objects.requireNonNull(bookRepository);
        this.categoryService = Objects.requireNonNull(categoryService);
        this.authorService = Objects.requireNonNull(authorService);
        this.emf = Objects.requireNonNull(emf);
        this.em = Objects.requireNonNull(em);
        this.loanableBookService = loanableBookService;
    }

    // TODO concurrency (BookServiceWithFailure)

    /// Finds a book by its ISBN or by its unique combination of title, publisher, author and published year.
    ///
    /// @param bookInfos The book information to search for.
    /// @return An `Optional<Book>` containing the found book, if any.
    @Transactional
    public Optional<Book> findByInfos(BookInfos bookInfos) {
        return findByInfos(bookInfos.author(), bookInfos);
    }

    /// Finds a book by its author and book information, checking both ISBN and a unique combination of attributes.
    ///
    /// @param author The name of the author.
    /// @param bookInfos The book information containing title, publisher, ISBN, and year.
    /// @return An `Optional<Book>` containing the found book if it exists.
    /// @throws NullPointerException If `author` or `bookInfos` is null.
    @Transactional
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

    /// Retrieves a book by its ID, ensuring categories and author are fetched.
    ///
    /// @param id The ID of the book to retrieve.
    /// @return An `Optional<Book>` containing the book if found.
    @Transactional
    public Optional<Book> findById(long id) {
        var q = """
                SELECT b
                FROM Book b
                LEFT JOIN FETCH b.categories
                LEFT JOIN FETCH b.author
                WHERE b.id= :id
                """;
        var query = em.createQuery(q, Book.class);
        query.setParameter("id", id);
        return query.getResultList().stream().findAny();
    }

    @Transactional
    public BookDetailsDTO getBookDetails(long id) {
        var book = findById(id).orElseThrow(() -> new BookNotFoundException(id));
        var availableCopies = loanableBookService.retrieveAllAvailableLoanableBooks(id).size();
        return BookDetailsDTO.from(book, availableCopies);
    }

    /// Persists a new book in the database, ensuring author and categories exist or are created.
    ///
    /// @param bookInfos The book information to register.
    /// @return The newly registered {@link Book} entity.
    @Transactional
    public Book registerBook(BookInfos bookInfos) {
        Objects.requireNonNull(bookInfos);

        var persistedAuthor = authorService.getOrInsertAuthor(bookInfos.author());
        var persistedCategories = categoryService.registerCategoriesByName(bookInfos.categories());

        var book = new Book(bookInfos.title(), persistedAuthor, bookInfos.description(), bookInfos.isbn(),
                bookInfos.publisher(), bookInfos.publishedYear(), bookInfos.pagesCount(),
                bookInfos.cover(), persistedCategories);
        em.persist(book);
        var authorCollection = authorService.getOrInsertAuthorCollection(persistedAuthor.getName());
        authorCollection.getBooks().add(book);
        // bidirectional mapping
        persistedCategories.forEach(category -> category.getBooks().add(book));
        return book;
    }

    /// Registers multiple books for a given author if they are not already registered.
    ///
    /// @param author The name of the author.
    /// @param bookInfosList The list of books to register.
    /// @return The number of books successfully registered.
    /// @throws NullPointerException If `author` or `bookInfosList` is null.
    @Transactional
    public int registerBooksByAuthorIfNotExists(String author, List<BookInfos> bookInfosList) {
        Objects.requireNonNull(author);
        Objects.requireNonNull(bookInfosList);
        var registered = 0;
        var persistedAuthor = authorService.getOrInsertAuthor(author);
        var authorCollection = authorService.getOrInsertAuthorCollection(author);
        for (var bookInfos : bookInfosList) {
            LOGGER.info("Book: {} | {} | {} | {}", bookInfos.title(), author, bookInfos.publisher(), bookInfos.publishedYear());
            if (findByInfos(author, bookInfos).isPresent()) {
                LOGGER.info("status: already registered");
                continue;
            }
            var persistedCategories = categoryService.registerCategoriesByName(bookInfos.categories());
            var book = new Book(bookInfos.title(), persistedAuthor, bookInfos.description(), bookInfos.isbn(),
                    bookInfos.publisher(), bookInfos.publishedYear(), bookInfos.pagesCount(),
                    bookInfos.cover(), persistedCategories);
            em.persist(book);
            LOGGER.info("status: registered");
            registered++;
            authorCollection.getBooks().add(book);
            // bidirectional mapping
            persistedCategories.forEach(category -> category.getBooks().add(book));
        }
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
                var cat = categoryService.findByName(search.content());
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
