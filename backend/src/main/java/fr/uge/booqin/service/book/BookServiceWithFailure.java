package fr.uge.booqin.service.book;

import fr.uge.booqin.controller.book.BookInfos;
import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.repository.book.BookRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceUnit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Objects;
import java.util.Optional;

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

    @Transactional
    public Book registerBook(BookInfos bookInfos) {
        var persistedAuthor = authorService.getOrInsertAuthor(bookInfos.author());
        var persistedCategories = categoryService.registerCategoriesByName(bookInfos.categories());

        var book = new Book(bookInfos.title(), persistedAuthor, bookInfos.description(), bookInfos.isbn(),
                bookInfos.publisher(), bookInfos.publishedYear(), bookInfos.pagesCount(),
                bookInfos.cover(), persistedCategories);
        em.persist(book);
        return book;
    }
}
