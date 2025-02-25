package fr.uge.booqin.service.book;

import fr.uge.booqin.api.GoogleBooksAPI;
import fr.uge.booqin.api.OpenLibraryAPI;
import fr.uge.booqin.controller.book.BookInfos;
import fr.uge.booqin.controller.book.RegisterBookController;
import fr.uge.booqin.hibernate.entity.book.Author;
import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.book.Category;
import fr.uge.booqin.model.search.Search;
import fr.uge.booqin.repository.book.AuthorRepository;
import fr.uge.booqin.repository.book.BookRepository;
import fr.uge.booqin.repository.book.CategoryRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceUnit;
import lombok.AllArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.*;

/// A service for managing books, including searching, registering, and retrieving books.
///
/// ## Dependencies
/// - {@link BookRepository} for accessing book data.
/// - {@link CategoryRepository} for managing book categories.
/// - {@link AuthorRepository} for handling authors.
/// - {@link EntityManagerFactory} and {@link EntityManager} for database interactions.
@AllArgsConstructor
@Service
public class BookService {
    private final BookRepository bookRepository;
    private final CategoryRepository categoryRepository;
    private final AuthorRepository authorRepository;
    @PersistenceUnit
    private final EntityManagerFactory emf;
    @PersistenceContext
    private final EntityManager em;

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

        var persistedAuthor = authorRepository.findByNameIgnoreCase(bookInfos.author())
                .orElseGet(() -> {
                    var newAuthor = new Author(bookInfos.author());
                    em.persist(newAuthor);
                    return newAuthor;
                });

        var persistedCategories = new HashSet<Category>();
        for (var categoryName : bookInfos.categories()) {
            var nameSanitized = categoryName.trim().toUpperCase();
            var category = categoryRepository.findByNameIgnoreCase(nameSanitized)
                    .orElseGet(() -> {
                        var newCategory = new Category(nameSanitized);
                        em.persist(newCategory);
                        return newCategory;
                    });
            persistedCategories.add(category);
        }

        var book = new Book(bookInfos.title(), persistedAuthor, bookInfos.description(), bookInfos.isbn(),
                bookInfos.publisher(), bookInfos.publishedYear(), bookInfos.pagesCount(),
                bookInfos.cover(), persistedCategories);
        em.persist(book);
        // bidirectional mapping
        persistedCategories.forEach(category -> category.getBooks().add(book));
        persistedAuthor.getBooks().add(book);
        return book;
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
                var cat = categoryRepository.findByName(search.content());
                yield cat.isEmpty() ? List.of() : bookRepository.findByCategoriesIsContaining(cat.get());
            }
        };
    }
}
