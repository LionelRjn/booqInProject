package fr.uge.booqin.service.book;

import fr.uge.booqin.controller.book.BookInfos;
import fr.uge.booqin.hibernate.entity.book.Book;
import net.datafaker.Faker;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;

import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.stream.IntStream;

@DataJpaTest
@Import({BookService.class, CategoryService.class, AuthorService.class, LoanableBookService.class})
public class BookServiceTest {

    @Autowired
    private BookService bookService;

    @Autowired
    private AuthorService authorService;

    @Autowired
    private TestEntityManager em;

    private final Faker faker = new Faker();
    private final Random random = new Random();

    private BookInfos createBookInfos() {
        return new BookInfos(
                "Spring Boot",
                "Craig Walls",
                "Manning",
                2020,
                300,
                "9781617292545",
                "A great book about Spring Boot",
                null,
                Set.of("Programming", "Software Development")
        );
    }

    private BookInfos createFakerBook() {
        var fakerBook = faker.book();
        var category = fakerBook.genre();
        return new BookInfos(
                fakerBook.title(),
                fakerBook.author(),
                fakerBook.publisher(),
                random.nextInt(Book.MIN_PUBLISHED_YEAR, Book.MAX_PUBLISHED_YEAR + 1),
                random.nextInt(1, Book.MAX_PAGES_COUNT + 1),
                null,
                null,
                null,
                Set.of(category, category + "2", category + "3")
        );
    }

    @Test
    public void shouldRegisterBookSuccessfully() {
        var bookInfos = createBookInfos();
        var savedBook = bookService.registerBook(bookInfos);

        Assertions.assertNotNull(savedBook);
        Assertions.assertNotNull(savedBook.getId());
        Assertions.assertEquals(bookInfos.title(), savedBook.getTitle());
        Assertions.assertEquals(bookInfos.author(), savedBook.getAuthor().getName());
        Assertions.assertEquals(2, savedBook.getCategories().size());
        // bidirectional mapping
        savedBook.getCategories().forEach(category -> Assertions.assertTrue(category.getBooks().contains(savedBook)));
        // author collection
        var collection = authorService.getOrInsertAuthorCollection(bookInfos.author());
        Assertions.assertNotNull(collection);
        Assertions.assertNotNull(collection.getId());
        Assertions.assertNotNull(collection.getBooks());
        Assertions.assertEquals(1, collection.getBooks().size());
        Assertions.assertTrue(collection.getBooks().contains(savedBook));
        Assertions.assertTrue(authorService.findAuthorCollectionId(bookInfos.author()).isPresent());
    }

    @Test
    public void shouldNotRegisterTwiceAuthorAndCategory() {
        var bookInfos = createBookInfos();
        var savedBook = bookService.registerBook(bookInfos);
        var bookInfos2 = new BookInfos(
                "Spring Boot in Action",
                "Craig Walls",
                "Manning",
                2016,
                264,
                "9781617292545",
                null,
                null,
                Set.of("Programming", "Software Development")
        );
        var savedBook2 = bookService.registerBook(bookInfos2);
        Assertions.assertEquals(savedBook.getAuthor().getId(), savedBook2.getAuthor().getId());
        Assertions.assertTrue(savedBook2.getCategories().containsAll(savedBook.getCategories()));
    }

    @Test
    public void shouldFindBookById() {
        var bookInfos = createBookInfos();
        var savedBook = bookService.registerBook(bookInfos);
        var foundBook = bookService.findById(savedBook.getId());
        Assertions.assertTrue(foundBook.isPresent());
        Assertions.assertEquals(bookInfos.title(), foundBook.orElseThrow().getTitle());
    }

    @Test
    public void shouldReturnEmptyWhenBookNotFoundById() {
        var foundBook = bookService.findById(9999L);
        Assertions.assertTrue(foundBook.isEmpty());
    }

    @Test
    public void shouldFindBookByInfosUsingISBN() {
        var bookInfos = createBookInfos();
        bookService.registerBook(bookInfos);
        var foundBook = bookService.findByInfos(bookInfos);
        Assertions.assertTrue(foundBook.isPresent());
        Assertions.assertEquals(bookInfos.isbn(), foundBook.get().getIsbn());
    }

    @Test
    public void shouldFindBookByInfosUsingUniqueCombination() {
        var bookInfos = createBookInfos();
        bookService.registerBook(bookInfos);
        var searchInfos = new BookInfos(
                "Spring Boot",
                "Craig Walls",
                "Manning",
                2020,
                300,
                null, // ISBN absent
                null,
                null,
                Set.of()
        );
        var foundBook = bookService.findByInfos(searchInfos);
        Assertions.assertTrue(foundBook.isPresent());
        Assertions.assertEquals(searchInfos.title(), foundBook.orElseThrow().getTitle());
    }

    @Test
    public void shouldReturnEmptyWhenBookNotFoundByInfos() {
        var searchInfos = new BookInfos(
                "Non-Existent Book",
                "Unknown Author",
                "Unknown Publisher",
                1234,
                300,
                null,
                null,
                null,
                Set.of()
        );
        var foundBook = bookService.findByInfos(searchInfos);
        Assertions.assertTrue(foundBook.isEmpty());
    }

    @Test
    public void shouldRegisterBookInfosInBatchByAuthor() {
        var author = "Author";
        var bookInfosList = IntStream.range(0, 10).mapToObj(i -> createFakerBook()).toList();
        var registered = bookService.registerBooksByAuthorIfNotExists(author, bookInfosList);
        Assertions.assertEquals(bookInfosList.size(), registered);
    }

    @Test
    public void shouldNotRegisterTwiceSameBookInfosInBatchByAuthor() {
        var book = createFakerBook();
        var author = book.author();
        var bookInfosList = List.of(book);
        var registered = bookService.registerBooksByAuthorIfNotExists(author, bookInfosList);
        Assertions.assertEquals(bookInfosList.size(), registered);
        registered = bookService.registerBooksByAuthorIfNotExists(author, bookInfosList);
        Assertions.assertEquals(0, registered);
    }

    @Test
    public void shouldReturnBooksInLast30Days() {
        var books = IntStream.range(0, 10).mapToObj(i -> createFakerBook()).map(bookService::registerBook).toList();
        var result = bookService.findAllInsertedInLast30Days();
        Assertions.assertEquals(books.size(), result.size());
        Assertions.assertTrue(result.containsAll(books));
    }
}
