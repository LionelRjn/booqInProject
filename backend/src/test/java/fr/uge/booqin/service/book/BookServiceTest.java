package fr.uge.booqin.service.book;

import fr.uge.booqin.controller.book.BookInfos;
import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.repository.book.AuthorRepository;
import fr.uge.booqin.repository.book.BookRepository;
import fr.uge.booqin.repository.book.CategoryRepository;
import net.datafaker.Faker;
import org.assertj.core.util.Streams;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.test.annotation.DirtiesContext;

import java.util.*;
import java.util.stream.IntStream;

@DataJpaTest
@Import({BookService.class, BookServiceWithFailure.class, CategoryService.class, AuthorService.class, AuthorServiceWithFailure.class, LoanableBookService.class, LoanableBookServiceWithFailure.class})
//@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
public class BookServiceTest {

    @Autowired
    private BookService bookService;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private AuthorRepository authorRepository;

    @Autowired
    private TestEntityManager em;


    private final Faker faker = new Faker();
    private final Random random = new Random();
    private BookRepository bookRepository;

    private BookInfos createBookInfos() {
        return new BookInfos(
                "Spring Boot",
                "Craig Walls",
                "Manning",
                2020,
                300,
                null,
                "9781617292545",
                "A great book about Spring Boot",
                null,
                Set.of("Programming", "Software Development")
        );
    }

    private BookInfos createFakerBook() {
        return createFakerBook("", null);
    }

    private BookInfos createFakerBook(String suffix, String author) {
        var fakerBook = faker.book();
        var category = fakerBook.genre();
        return new BookInfos(
                fakerBook.title() + suffix,
                author == null ? fakerBook.author() + suffix : author,
                fakerBook.publisher() + suffix,
                random.nextInt(Book.MIN_PUBLISHED_YEAR, Book.MAX_PUBLISHED_YEAR + 1),
                random.nextInt(1, Book.MAX_PAGES_COUNT + 1),
                null,
                null,
                null,
                null,
                Set.of(category + suffix, category + "2" + suffix, category + "3" + suffix)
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
        Assertions.assertEquals(bookInfos.categories().size(), savedBook.getCategories().size());
        // bidirectional mapping
        savedBook.getCategories().forEach(category -> Assertions.assertTrue(category.getBooks().contains(savedBook)));
        // author collection
        var collection = authorRepository.findAuthorCollection(bookInfos.author()).orElseThrow();
        Assertions.assertNotNull(collection);
        Assertions.assertNotNull(collection.getId());
        Assertions.assertNotNull(collection.getBooks());
        Assertions.assertEquals(1, collection.getBooks().size());
        Assertions.assertTrue(collection.getBooks().contains(savedBook));
        Assertions.assertTrue(authorRepository.findAuthorCollectionId(bookInfos.author()).isPresent());
    }

    @Test
    public void shouldRegisterConcurrentlySameBookSuccessfully() throws InterruptedException {
        var bookInfos = createBookInfos();
        var numThreads = 10;
        var threads = new ArrayList<Thread>(numThreads);
        IntStream.range(0, numThreads).forEach(i -> {
            var thread = new Thread(() -> {
                bookService.registerBook(bookInfos);
            });
            thread.start();
            threads.add(thread);
        });
        for (var thread : threads) {
            thread.join();
        }
        // one copy of the book must be registered
        var book = bookService.findByInfos(bookInfos);
        Assertions.assertTrue(book.isPresent());
    }

    @Test
    public void shouldRegisterConcurrentlyDifferentBookSuccessfully() throws InterruptedException {
        var numThreads = 10;
        var threads = new ArrayList<Thread>(numThreads);
        var books = IntStream.range(0, numThreads).mapToObj(i -> createFakerBook(Integer.toString(i), null)).toList();
        IntStream.range(0, numThreads).forEach(i -> {
            var thread = new Thread(() -> {
                var book = books.get(i);
                bookService.registerBook(book);
            });
            thread.start();
            threads.add(thread);
        });
        for (var thread : threads) {
            thread.join();
        }
        books.forEach(book -> {
           var persistedBook = bookService.findByInfos(book);
           Assertions.assertTrue(persistedBook.isPresent());
        });
    }

    @Test
    // For some reason, there's a book called 'Spring Boot' in the category's book set, surely from another test,
    // as this problem only occurs when all tests are run together.
    // Setting this annotation ensures that the test passes when all the tests are run together.
    @DirtiesContext(methodMode = DirtiesContext.MethodMode.BEFORE_METHOD)
    public void shouldRegisterConcurrentlyDifferentBooksWithSameCategoryAndAuthorSuccessfully() throws InterruptedException {
        var numThreads = 10;
        var threads = new ArrayList<Thread>(numThreads);
        var category = "Programming";
        var author = "Craig Walls";
        IntStream.range(0, numThreads).forEach(i -> {
            var thread = new Thread(() -> {
                var book = new BookInfos(
                        "Spring Boot in Action" + i,
                        author,
                        "Manning",
                        2016,
                        264,
                        null,
                        null,
                        null,
                        null,
                        Set.of(category)
                );
                bookService.registerBook(book);
            });
            thread.start();
            threads.add(thread);
        });
        for (var thread : threads) {
            thread.join();
        }
        var persistedCategory = categoryRepository.findByNameIgnoreCase(category);
        Assertions.assertTrue(persistedCategory.isPresent());
        Assertions.assertEquals(numThreads, persistedCategory.orElseThrow().getBooks().size());
        var authorCollection = authorRepository.findAuthorCollection(author);
        Assertions.assertTrue(authorCollection.isPresent());
        Assertions.assertEquals(numThreads, authorCollection.orElseThrow().getBooks().size());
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
                null,
                "9781617292545",
                null,
                null,
                Set.of("Programming", "Software Development")
        );
        var savedBook2 = bookService.registerBook(bookInfos2);
        Assertions.assertEquals(savedBook.getAuthor().getId(), savedBook2.getAuthor().getId());
        var allCategories = Streams.stream(categoryRepository.findAll()).toList();
        Assertions.assertEquals(2, allCategories.size());
    }

    @Test
    public void shouldFindBookById() {
        var bookInfos = createBookInfos();
        var savedBook = bookService.registerBook(bookInfos);
        var foundBook = bookService.findByIdFetchCategoriesAndAuthor(savedBook.getId());
        Assertions.assertTrue(foundBook.isPresent());
        Assertions.assertEquals(bookInfos.title(), foundBook.orElseThrow().getTitle());
    }

    @Test
    public void shouldReturnEmptyWhenBookNotFoundById() {
        var foundBook = bookService.findByIdFetchCategoriesAndAuthor(9999L);
        Assertions.assertTrue(foundBook.isEmpty());
    }

    @Test
    public void shouldFindBookByInfosUsingISBN() {
        var bookInfos = createBookInfos();
        bookService.registerBook(bookInfos);
        var foundBook = bookService.findByInfos(bookInfos);
        Assertions.assertTrue(foundBook.isPresent());
        Assertions.assertEquals(bookInfos.isbn10(), foundBook.get().getIsbn10());
        Assertions.assertEquals(bookInfos.isbn13(), foundBook.get().getIsbn13());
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
                null, // ISBN10
                null, // ISBN13 absent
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
                null,
                Set.of()
        );
        var foundBook = bookService.findByInfos(searchInfos);
        Assertions.assertTrue(foundBook.isEmpty());
    }

    @Test
    public void shouldRegisterMultipleBooksWithSameAuthor() {
        var author = "Author";
        var bookInfosList = IntStream.range(0, 10).mapToObj(i -> createFakerBook("", author)).toList();
        var registered = bookService.registerBooksByAuthor(author, bookInfosList);
        Assertions.assertEquals(bookInfosList.size(), registered.size());
        var collection = authorRepository.findAuthorCollection(author).orElseThrow();
        Assertions.assertEquals(bookInfosList.size(), collection.getBooks().size());
    }

    @Test
    public void shouldRegisterConcurrentlyBooksWithSameAuthor() throws InterruptedException {
        var author = "Author";
        var numThreads = 10;
        var threads = new ArrayList<Thread>(numThreads);
        IntStream.range(0, numThreads).forEach(i -> {
            var thread = new Thread(() -> {
               var books = List.of(createFakerBook(Integer.toString(i), author));
               var persistedBooks = bookService.registerBooksByAuthor(author, books);
                Assertions.assertEquals(books.size(), persistedBooks.size());
                persistedBooks.forEach(persistedBook -> {
                    persistedBook.getCategories().forEach(category -> {
                        Assertions.assertTrue(categoryRepository.findByNameIgnoreCase(category.getName()).orElseThrow().getBooks().contains(persistedBook));
                    });
                    var authorCollection = authorRepository.findAuthorCollection(author).orElseThrow();
                    Assertions.assertTrue(authorCollection.getBooks().contains(persistedBook));
                });
            });
            thread.start();
            threads.add(thread);
        });
        for (var thread : threads) {
            thread.join();
        }
        var authorCollection = authorRepository.findAuthorCollection(author).orElseThrow();
        Assertions.assertEquals(numThreads, authorCollection.getBooks().size());
    }

    @Test
    public void shouldNotRegisterTwiceSameBookInfosInBatchByAuthor() {
        var book = createFakerBook();
        var author = book.author();
        var bookInfosList = List.of(book);
        var registered = bookService.registerBooksByAuthor(author, bookInfosList);
        Assertions.assertEquals(bookInfosList.size(), registered.size());
        registered = bookService.registerBooksByAuthor(author, bookInfosList);
        Assertions.assertEquals(0, registered.size());
    }

    @Test
    public void shouldReturnBooksInLast30Days() {
        var books = IntStream.range(0, 10).mapToObj(i -> createFakerBook()).map(bookService::registerBook).toList();
        var result = bookService.findAllInsertedInLast30Days();
        Assertions.assertEquals(books.size(), result.size());
        Assertions.assertTrue(result.containsAll(books));
    }

    @Test
    public void shouldDeleteBook() {
        var book = createFakerBook();
        var persistedBook = bookService.registerBook(book);
        Assertions.assertNotNull(persistedBook.getId());
        Assertions.assertTrue(bookService.removeBook(persistedBook.getId()));
        // TODO check other entities (comments, votes, etc.)
        Assertions.assertTrue(bookService.findByIdFetchCategoriesAndAuthor(persistedBook.getId()).isEmpty());
    }

    @Test
    public void shouldDeleteBookConcurrently() throws InterruptedException {
        var book = createFakerBook();
        var numThreads = 10;
        var threads = new ArrayList<Thread>(numThreads);
        IntStream.range(0, numThreads).forEach(i -> {
            var thread = new Thread(() -> {
                var persistedBook = bookService.registerBook(book);
                Assertions.assertTrue(bookService.findByIdFetchCategoriesAndAuthor(persistedBook.getId()).isPresent());
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    throw new AssertionError(e);
                }
                var a = bookService.removeBook(persistedBook.getId());
                Assertions.assertTrue(bookService.findByIdFetchCategoriesAndAuthor(persistedBook.getId()).isEmpty());
                System.out.println(a);
            });
            threads.add(thread);
        });
        threads.forEach(Thread::start);
        for (var thread : threads) {
            thread.join();
        }
    }
}
