package fr.uge.booqin.service.book;

import fr.uge.booqin.controller.book.BookInfos;
import fr.uge.booqin.hibernate.entity.book.Author;
import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.book.Category;
import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.repository.book.BookRepository;
import fr.uge.booqin.repository.collection.CollectionRepository;
import fr.uge.booqin.repository.comment.BookCommentRepository;
import fr.uge.booqin.repository.vote.BookCommentVoteRepository;
import fr.uge.booqin.repository.vote.BookVoteRepository;
import fr.uge.booqin.service.collection.CollectionService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceUnit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Objects;
import java.util.stream.Collectors;

/// A service for managing books.
@Service
public class BookServiceWithFailure {

    private final BookRepository bookRepository;
    private final CategoryService categoryService;
    private final AuthorService authorService;
    private final CollectionRepository collectionRepository;
    private final BookVoteRepository bookVoteRepository;
    private final BookCommentRepository bookCommentRepository;
    private final BookCommentVoteRepository bookCommentVoteRepository;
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
    public BookServiceWithFailure(
            BookRepository bookRepository,
            CategoryService categoryService,
            AuthorService authorService,
            CollectionRepository collectionRepository,
            BookVoteRepository bookVoteRepository,
            BookCommentRepository bookCommentRepository,
            BookCommentVoteRepository bookCommentVoteRepository,
            EntityManagerFactory emf,
            EntityManager em) {
        this.bookRepository = Objects.requireNonNull(bookRepository);
        this.categoryService = Objects.requireNonNull(categoryService);
        this.authorService = Objects.requireNonNull(authorService);
        this.collectionRepository = Objects.requireNonNull(collectionRepository);
        this.bookVoteRepository = Objects.requireNonNull(bookVoteRepository);
        this.bookCommentRepository = Objects.requireNonNull(bookCommentRepository);
        this.bookCommentVoteRepository = Objects.requireNonNull(bookCommentVoteRepository);
        this.emf = Objects.requireNonNull(emf);
        this.em = Objects.requireNonNull(em);
    }

    /// Registers a new book and ensures the author's collection is created atomically.
    ///
    /// @param bookInfos The details of the book to register.
    /// @return The newly persisted `Book` entity.
    @Transactional
    public Book registerBook(BookInfos bookInfos) {
        var authorName = bookInfos.author();
        var persistedAuthor = authorService.findByNameIgnoreCase(authorName).orElseGet(() -> {
            var author = new Author(authorName);
            em.persist(author);
            // A thread safe way to create an author's collection is to create it at the same time as the author entity.
            // Only one thread is guaranteed to execute this code, as all others will have thrown an exception with the em.persist above
            // (thanks to the unique constraint on the author name).
            // Why persist an author collection instead of using a bidirectional mapping with Book in the Author entity ?
            // @OneToMany(mappedBy = "author")
            // private Set<Book> books = new HashSet<>();
            // author collections must appear in the search result, and not persisting them means splitting the collections into two
            // groups (user collection and author collection) in the client, with their own endpoints
            // (/collections/{collectionId} and /authors/collection/{authorId}) to visualize them, since they are not the same entity.

            // A unique constraint on the title and user_id in the BookCollection entity did not work with H2 during tests,
            // this may be because the user_id is always null in an author collection.
            // @UniqueConstraint(name = "unique_user_collection", columnNames = {"title", "user_id"})
            var collection = new BookCollection(authorName + " books", true, null, new HashSet<>());
            collection.setUser(null);
            em.persist(collection);
            return author;
        });
        var book = new Book(bookInfos.title(), persistedAuthor, bookInfos.description(), bookInfos.isbn10(),
                bookInfos.isbn13(), bookInfos.publisher(), bookInfos.publishedYear(), bookInfos.pagesCount(),
                bookInfos.cover());
        var categories = bookInfos.categories().stream()
                .map(category -> categoryService.findByNameIgnoreCase(category).orElseGet(() -> {
                    var persistedCategory = new Category(category);
                    em.persist(persistedCategory);
                    return persistedCategory;
                }))
                .collect(Collectors.toSet());
        em.persist(book);
        book.addCategories(categories);
        return book;
    }

    /// Removes a book by its ID, ensuring all related entities are properly handled.
    ///
    /// @param id The ID of the book to remove.
    /// @return `true` if the book was deleted, `false` otherwise.
    @Transactional
    public boolean removeBook(long id) {
        var bookOpt = bookRepository.findById(id);
        if (bookOpt.isEmpty()) {
            return false;
        }
        var book = bookOpt.orElseThrow();
        // TODO: other entities
        book.removeCategories(book.getCategories());
        var collections = collectionRepository.findCollectionsContainingBook(book);
        for (var collection : collections) {
            collection.removeBook(book);
        }
        // remove cascade => waitingList, comments, followers
        var votes = bookVoteRepository.findByEntity(book);
        for (var vote : votes) {
            em.remove(vote);
        }
        var comments = bookCommentRepository.findByBook(book);
        for (var comment : comments){
            var commentVotes = bookCommentVoteRepository.findByEntity(comment);
            for (var vote : commentVotes){
                em.remove(vote);
            }
        }
        em.remove(book);
        return true;
    }
}
