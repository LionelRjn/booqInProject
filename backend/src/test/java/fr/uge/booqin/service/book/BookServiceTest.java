package fr.uge.booqin.service.book;

import fr.uge.booqin.controller.book.BookInfos;
import fr.uge.booqin.repository.book.BookRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;

import java.util.Set;

@DataJpaTest
@Import(BookService.class)
public class BookServiceTest {

    @Autowired
    private BookService bookService;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private TestEntityManager em;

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
        Assertions.assertTrue(savedBook.getAuthor().getBooks().contains(savedBook));
        savedBook.getCategories().forEach(category -> Assertions.assertTrue(category.getBooks().contains(savedBook)));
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
    public void shouldFindBookByInfosUsingTitleAuthorPublisher() {
        BookInfos bookInfos = createBookInfos();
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
        BookInfos searchInfos = new BookInfos(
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
}
