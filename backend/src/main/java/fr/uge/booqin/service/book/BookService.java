package fr.uge.booqin.service.book;

import fr.uge.booqin.controller.book.BookInfos;
import fr.uge.booqin.hibernate.entity.book.Author;
import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.book.Category;
import fr.uge.booqin.model.searchbar.Search;
import fr.uge.booqin.repository.book.AuthorRepository;
import fr.uge.booqin.repository.book.BookRepository;
import fr.uge.booqin.repository.book.CategoryRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceUnit;
import lombok.AllArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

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
        return bookRepository.findByUniqueCombination(bookInfos.title(), bookInfos.publisher(), bookInfos.author());
    }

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
    public Book registerBook(BookInfos bookInfos) {
        Objects.requireNonNull(bookInfos);

        var author = authorRepository.findByNameIgnoreCase(bookInfos.author())
                .orElseGet(() -> {
                    var newAuthor = new Author(bookInfos.author());
                    em.persist(newAuthor);
                    return newAuthor;
                });

        var categories = new HashSet<Category>();
        for (var categoryName : bookInfos.categories()) {
            var category = categoryRepository.findByNameIgnoreCase(categoryName)
                    .orElseGet(() -> {
                        var newCategory = new Category(categoryName);
                        em.persist(newCategory);
                        return newCategory;
                    });
            categories.add(category);
        }

        var book = new Book(bookInfos.title(), author, bookInfos.description(), bookInfos.isbn(),
                bookInfos.publisher(), bookInfos.publishedYear(), bookInfos.pagesCount(),
                bookInfos.cover(), categories);
        em.persist(book);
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

    @Transactional
    public void populateMockData() {
        var history = categoryRepository.save(new Category("Histoire"));
        var romance = categoryRepository.save(new Category("Romance"));
        bookRepository.save(buildMockBook("Harry Potter", "Sami", "loremploremp ipsum loremp ipsum loremp ipsum loremp ipsum  ipsum", Set.of(romance, history)));
        bookRepository.save(buildMockBook("Hunger Games", "Lionel", "Une histoire de fou avec un protagoniste qui s'appelle pas Potter.", Set.of(romance)));
        bookRepository.save(buildMockBook("L'Histoire de France avec un grand H", "Samuel Jackson Jr", "Dans cet ouvrage S. Jackson Jr parle de la naissance de la france.", Set.of()));
        bookRepository.save(buildMockBook("loremp ipsum loremp ipsum", "Pascal Histoire", "loremp ipsum loremp ipsumloremp ipsum loremp ipsum loremp ipsum loremp ipsum", Set.of()));
        bookRepository.save(buildMockBook("loremp ipsum loremp ipsum", "John Smith", "loremp ipsum loremp ipsumloremp ipsum loremp ipsum loremp ipsum loremp ipsum", Set.of()));


    }

    private Book buildMockBook(String title, String author, String description, Set<Category> categories) {
        return new Book(title, new Author(author), description, "mockISBN", "mockPublisher", 1915, 78, null, categories);
    }
}
