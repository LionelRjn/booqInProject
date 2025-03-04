package fr.uge.booqin.service.book;

import fr.uge.booqin.controller.book.BookInfos;
import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.book.Category;
import fr.uge.booqin.model.search.Search;
import fr.uge.booqin.repository.book.BookRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    /// Initializes the book service with necessary dependencies.
    ///
    /// @param bookRepository The repository for accessing book data.
    /// @param categoryService the service for managing book categories.
    /// @param authorService the service for handling book authors.
    /// @param emf The entity manager factory.
    /// @param em The entity manager for database interactions.
    public BookService(BookRepository bookRepository, CategoryService categoryService, AuthorService authorService, EntityManagerFactory emf, EntityManager em) {
        this.bookRepository = Objects.requireNonNull(bookRepository);
        this.categoryService = Objects.requireNonNull(categoryService);
        this.authorService = Objects.requireNonNull(authorService);
        this.emf = Objects.requireNonNull(emf);
        this.em = Objects.requireNonNull(em);
    }

    // TODO concurrency (BookServiceWithFailure)

    /// Finds a book by its ISBN or by its unique combination of title, publisher, author and published year.
    ///
    /// @param bookInfos The book information to search for.
    /// @return An `Optional<Book>` containing the found book, if any.
    @Transactional
    public Optional<Book> findByInfos(BookInfos bookInfos) {
        Objects.requireNonNull(bookInfos);
        if (bookInfos.isbn() != null && !bookInfos.isbn().isBlank()) {
            var bookOpt = bookRepository.findByIsbn(bookInfos.isbn());
            // If false, maybe the similar book don't have an isbn
            if (bookOpt.isPresent()) {
                return bookOpt;
            }
        }
        return bookRepository.findByUniqueCombination(bookInfos.title(), bookInfos.publisher(), bookInfos.author(), bookInfos.publishedYear());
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
        // bidirectional mapping
        persistedCategories.forEach(category -> category.getBooks().add(book));
        persistedAuthor.getBooks().add(book);
        return book;
    }

    @Transactional
    public int registerBooksByAuthorIfNotExists(String author, List<BookInfos> bookInfosList) {
        var registered = 0;
        Objects.requireNonNull(author);
        Objects.requireNonNull(bookInfosList);
        var persistedAuthor = authorService.getOrInsertAuthor(author);
        for (var bookInfos : bookInfosList) {
            LOGGER.info("Book: {} | {} | {} | {}", bookInfos.title(), bookInfos.author(), bookInfos.publisher(), bookInfos.publishedYear());
            if (findByInfos(bookInfos).isPresent()) {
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
            // bidirectional mapping
            persistedCategories.forEach(category -> category.getBooks().add(book));
            persistedAuthor.getBooks().add(book);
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
}
