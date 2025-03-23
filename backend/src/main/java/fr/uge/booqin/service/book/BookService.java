package fr.uge.booqin.service.book;

import fr.uge.booqin.controller.book.BookInfos;
import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.model.book.BookDetailsDTO;
import fr.uge.booqin.model.search.Search;
import fr.uge.booqin.repository.book.BookRepository;
import fr.uge.booqin.repository.user.UserRepository;
import fr.uge.booqin.rest.book.BookNotFoundException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceUnit;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.*;

/// A service for managing books.
@Service
@Slf4j
public class BookService {
    private final BookRepository bookRepository;
    private final BookServiceWithFailure bookServiceWithFailure;
    private final CategoryService categoryService;
    private final AuthorService authorService;
    @PersistenceUnit
    private final EntityManagerFactory emf;
    @PersistenceContext
    private final EntityManager em;
    private final LoanableBookService loanableBookService;
    private final UserRepository userRepository;

    /// Initializes the book service with necessary dependencies.
    ///
    /// @param bookRepository The repository for accessing book data.
    /// @param bookServiceWithFailure The service handling concurrent insertions.
    /// @param categoryService the service for managing book categories.
    /// @param authorService the service for handling book authors.
    /// @param emf The entity manager factory.
    /// @param em The entity manager for database interactions.
    public BookService(
            BookRepository bookRepository,
            BookServiceWithFailure bookServiceWithFailure,
            CategoryService categoryService,
            AuthorService authorService,
            LoanableBookService loanableBookService,
            EntityManagerFactory emf,
            EntityManager em, UserRepository userRepository) {
        this.bookRepository = Objects.requireNonNull(bookRepository);
        this.bookServiceWithFailure = Objects.requireNonNull(bookServiceWithFailure);
        this.categoryService = Objects.requireNonNull(categoryService);
        this.authorService = Objects.requireNonNull(authorService);
        this.emf = Objects.requireNonNull(emf);
        this.em = Objects.requireNonNull(em);
        this.loanableBookService = loanableBookService;
        this.userRepository = userRepository;
    }

    /// Finds a book by its ISBN or by its unique combination of title, publisher, author and published year.
    ///
    /// @param bookInfos The book information to search for.
    /// @return An `Optional<Book>` containing the found book, if any.
    /// /// @throws NullPointerException If `bookInfos` is null.
    public Optional<Book> findByInfos(BookInfos bookInfos) {
        Objects.requireNonNull(bookInfos);
        if (StringUtils.hasText(bookInfos.isbn10()) || StringUtils.hasText(bookInfos.isbn13())) {
            var bookOpt = bookRepository.findByIsbn(bookInfos.isbn10(), bookInfos.isbn13());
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
    public Optional<Book> findByIdFetchCategoriesAndAuthor(long id) {
        return bookRepository.findByIdFetchCategoriesAndAuthor(id);
    }

    public Optional<Book> findByISBN(String isbn) {
        return bookRepository.findByIsbn(isbn);
    }

    @Transactional
    public BookDetailsDTO getBookDetails(String username, long id) {
        var book = findByIdFetchCategoriesAndAuthor(id).orElseThrow(() -> new BookNotFoundException(id));
        var user = userRepository.findByUsername(username).orElseThrow(() -> new IllegalArgumentException("User " + username + " not found !"));
        var availableCopies = loanableBookService.retrieveAllAvailableLoanableBooksForUser(user, id).size();
        return BookDetailsDTO.from(book, availableCopies);
    }

    /// Persists a new book in the database, ensuring author and categories exist or are created.
    ///
    /// @param bookInfos The book information to register.
    /// @return The newly registered {@link Book} entity.
    public Book registerBook(BookInfos bookInfos) {
        Objects.requireNonNull(bookInfos);
        while (true) {
            var existingBook = findByInfos(bookInfos);
            if (existingBook.isPresent()) {
                return existingBook.orElseThrow();
            }
            try {
                var book = bookServiceWithFailure.registerBook(bookInfos);
                authorService.insertBookInAuthorCollection(bookInfos.author(), book);
                return book;
            } catch (DataIntegrityViolationException e) {
                // Existing category, author, book
                continue;
            }
        }
    }

    /// Registers multiple books by a given author, ensuring consistency in author names and handling concurrent insertions.
    ///
    /// @param author The name of the author for whom books are being registered.
    /// @param bookInfosList The list of books to register.
    /// @return A list of successfully registered `Book` entities.
    /// @throws IllegalStateException If a book's author does not match the provided `author`.
    /// @throws NullPointerException If `author` or `bookInfosList` is null.
    public List<Book> registerBooksByAuthor(String author, List<BookInfos> bookInfosList) {
        Objects.requireNonNull(author);
        Objects.requireNonNull(bookInfosList);
        var registered =  new ArrayList<Book>(bookInfosList.size());
        for (var bookInfos : bookInfosList) {
            log.info("Book: {} | {} | {} | {}", bookInfos.title(), bookInfos.author(), bookInfos.publisher(), bookInfos.publishedYear());
            if (!author.equals(bookInfos.author())) {
                throw new IllegalArgumentException(bookInfos.author() + " != " + author);
            }
            while (true) {
                if (findByInfos(bookInfos).isPresent()) {
                    log.info("status: already registered");
                    break;
                }
                try {
                    var book = bookServiceWithFailure.registerBook(bookInfos);
                    registered.add(book);
                    log.info("status: persisted");
                    break;
                } catch (DataIntegrityViolationException e) {
                    // Existing category, author, book
                    continue;
                }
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
        return bookRepository.findByDateAddedAfter(dateThreshold);
    }

    /// Attempts to remove a book by its ID, retrying in case of concurrent update failures.
    ///
    ///
    /// @param id The ID of the book to remove.
    /// @return `true` if the book was deleted, `false` otherwise.
    public boolean removeBook(long id) {
        while (true) {
            try {
                return bookServiceWithFailure.removeBook(id);
            } catch (OptimisticLockingFailureException e) {
                continue;
            }
        }
    }

    /// Checks if a user has the necessary role to delete a book.
    ///
    /// @param principal The currently authenticated user.
    /// @return `true` if the user can delete books, `false` otherwise.
    public static boolean userCanDeleteBook(Principal principal) {
        if (principal == null) {
            return false;
        }
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(role -> role.equals("ROLE_ADMIN"));
    }
}
