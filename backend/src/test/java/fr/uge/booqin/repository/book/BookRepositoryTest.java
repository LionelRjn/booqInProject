package fr.uge.booqin.repository.book;

import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.book.Category;
import fr.uge.booqin.utils.MockBookUtils;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@DataJpaTest
public class BookRepositoryTest {
    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private TestEntityManager entityManager;
    @Autowired
    private CategoryRepository categoryRepository;

    @Test
    public void shouldFindBookByUniqueCombination() {
        var book = MockBookUtils.buildMockBook("Spring Boot", "Craig Walls", null, Set.of(new Category("Programming"), new Category("Spring Framework")));
        var savedBook = entityManager.persist(book);

        var foundBook = bookRepository.findByUniqueCombination(
                "Spring Boot",
                "mockPublisher", // from MockBookUtils
                "Craig Walls",
                1915 // from MockBookUtils
        );

        Assertions.assertTrue(foundBook.isPresent());
        Assertions.assertEquals(savedBook.getTitle(), foundBook.orElseThrow().getTitle());
        Assertions.assertEquals(savedBook.getAuthor().getName(), foundBook.get().getAuthor().getName());
    }

    @Test
    public void shouldReturnEmptyWhenBookDoesNotExistByUniqueCombination() {
        var foundBook = bookRepository.findByUniqueCombination(
                "Non-Existent Book",
                "Unknown Publisher",
                "Unknown Author",
                1234
        );

        Assertions.assertTrue(foundBook.isEmpty());
    }

    @Test
    public void shouldFindBookByIsbn10() {
        var book = MockBookUtils.buildMockBook("Spring Boot", "Craig Walls", null, Set.of(new Category("Programming"), new Category("Spring Framework")));
        book.setIsbn13(null);
        book.setIsbn10("1617292540");
        var savedBook = entityManager.persist(book);

        var foundBook = bookRepository.findByIsbn("1617292540", null);

        Assertions.assertTrue(foundBook.isPresent());
        Assertions.assertEquals(savedBook.getIsbn10(), foundBook.get().getIsbn10());
    }

    @Test
    public void shouldFindBookByIsbn13() {
        var book = MockBookUtils.buildMockBook("Spring Boot", "Craig Walls", null, Set.of(new Category("Programming"), new Category("Spring Framework")));
        var savedBook = entityManager.persist(book);

        var foundBook = bookRepository.findByIsbn(null, "9781617292545");

        Assertions.assertTrue(foundBook.isPresent());
        Assertions.assertEquals(savedBook.getIsbn13(), foundBook.get().getIsbn13());
    }

    @Test
    public void shouldReturnEmptyWhenBookDoesNotExistByIsbn() {
        var foundBook = bookRepository.findByIsbn("0000000000000", "0000000000000");

        Assertions.assertTrue(foundBook.isEmpty());
    }

    @Test
    public void shouldReturnEmptyWhenBookDoesNotExistByIsbnNull() {
        var foundBook = bookRepository.findByIsbn(null, null);

        Assertions.assertTrue(foundBook.isEmpty());
    }

    @Test
    public void shouldReturnBooksInsertedOnOrAfterDate() {
        var books = new ArrayList<Book>();
        books.add(bookRepository.save(MockBookUtils.buildMockBook("A", "A", null, Set.of())));
        books.add(bookRepository.save( MockBookUtils.buildMockBook("B", "B", null, Set.of())));
        books.add(bookRepository.save( MockBookUtils.buildMockBook("C", "C", null, Set.of())));
        books.add(bookRepository.save( MockBookUtils.buildMockBook("D", "D", null, Set.of())));
        books.add(bookRepository.save( MockBookUtils.buildMockBook("E", "E", null, Set.of())));
        var result = bookRepository.findByDateAddedAfter(LocalDateTime.now().minusDays(30));
        Assertions.assertEquals(books.size(), result.size());
        Assertions.assertTrue(result.containsAll(books));
    }

    @Test
    public void findByGlobalSearchTest() {
        var history = categoryRepository.save(new Category("Histoire"));
        var romance = categoryRepository.save(new Category("Romance"));
        var b1 =bookRepository.save(MockBookUtils.buildMockBook("Harry Potter", "Sami", "loremploremp ipsum loremp ipsum loremp ipsum loremp ipsum  ipsum", Set.of(romance, history)));
        var b2 = bookRepository.save( MockBookUtils.buildMockBook("Hunger Games", "Lionel", "Une histoire de fou avec un protagoniste qui s'appelle pas Potter.", Set.of(romance)));
        var b3 = bookRepository.save( MockBookUtils.buildMockBook("L'Histoire de France avec un grand H", "Samuel Jackson Jr", "Dans cet ouvrage S. Jackson Jr parle de la naissance de la france.", Set.of()));
        var b4 = bookRepository.save( MockBookUtils.buildMockBook("loremp ipsum loremp ipsum", "Pascal Histoire", "loremp ipsum loremp ipsumloremp ipsum loremp ipsum loremp ipsum loremp ipsum", Set.of()));
        var b5 = bookRepository.save( MockBookUtils.buildMockBook("loremp ipsum loremp ipsum", "John Smith", "loremp ipsum loremp ipsumloremp ipsum loremp ipsum loremp ipsum loremp ipsum", Set.of()));

        var resultList = bookRepository.findByGlobalSearch("Histoire");

        resultList.forEach(res -> System.out.println(res.getAuthor().getName()));
        Assertions.assertEquals(3, resultList.size());
        Assertions.assertTrue(resultList.containsAll(List.of(b1, b3, b4)));
    }

    @Test
    public void findByAuthor_NameContainingIgnoreCaseTest() {
        var b1 = bookRepository.save(MockBookUtils.fromAuthor("Samuel jackson Jr"));
        var b2 = bookRepository.save(MockBookUtils.fromAuthor("Jackson"));
        var b3 = bookRepository.save(MockBookUtils.fromAuthor("John Smith"));
        var resultList = bookRepository.findByAuthor_NameContainingIgnoreCase("Jackson");
        Assertions.assertEquals(2, resultList.size());
        Assertions.assertTrue(resultList.containsAll(List.of(b1, b2)));
    }

    @Test
    public void findByCategoriesIsContainingTest() {
        var history = categoryRepository.save(new Category("History"));
        var romance = categoryRepository.save(new Category("Romance"));
        var b1 = bookRepository.save( MockBookUtils.withCategories(Set.of()));
        var b2 = bookRepository.save(MockBookUtils.withCategories(Set.of(romance, history)));
        var b3 = bookRepository.save(MockBookUtils.withCategories(Set.of(romance)));
        var b4 = bookRepository.save(MockBookUtils.withCategories(Set.of(history)));
        var resultList = bookRepository.findByCategoriesIsContaining(history);
        Assertions.assertEquals(2, resultList.size());
        Assertions.assertTrue(resultList.containsAll(List.of(b2, b4)));
    }

    @Test
    public void findByTitleContainingIgnoreCaseTest() {
        var b1 = bookRepository.save(MockBookUtils.fromName("Harry Potter"));
        var b2 = bookRepository.save(MockBookUtils.fromName("harry potter"));
        var b3 = bookRepository.save(MockBookUtils.fromName("Glee"));
        var b4 = bookRepository.save(MockBookUtils.fromName("Les aventures de Harry Potter vol.3"));
        var b5 = bookRepository.save(MockBookUtils.fromName("Les aventures de harry potter vol.4"));
        var b6 = bookRepository.save(MockBookUtils.fromName("Les aventures de harrypotter vol.5"));

        var resultList = bookRepository.findByTitleContainingIgnoreCase("Harry Potter");
        Assertions.assertEquals(4, resultList.size());
        Assertions.assertTrue(resultList.containsAll(List.of(b1, b2, b4, b5)));


    }

    @Test
    public void findByAdvancedSearchTest_AllParameters() {
        var history = categoryRepository.save(new Category("Histoire"));
        var romance = categoryRepository.save(new Category("Romance"));
        var b1 =bookRepository.save(MockBookUtils.buildMockBook("Harry Potter", "Sami", "loremploremp ipsum loremp ipsum loremp ipsum loremp ipsum  ipsum", Set.of(romance, history)));
        var b2 = bookRepository.save( MockBookUtils.buildMockBook("Hunger Games", "Lionel", "Une histoire de fou avec un protagoniste qui s'appelle pas Potter.", Set.of(romance)));
        var b3 = bookRepository.save( MockBookUtils.buildMockBook("L'Histoire de France avec un grand H", "Samuel Jackson Jr", "Dans cet ouvrage S. Jackson Jr parle de la naissance de la france.", Set.of(romance)));
        var b4 = bookRepository.save( MockBookUtils.buildMockBook("loremp ipsum loremp ipsum", "Pascal Histoire", "loremp ipsum loremp ipsumloremp ipsum loremp ipsum loremp ipsum loremp ipsum", Set.of()));
        var b5 = bookRepository.save( MockBookUtils.buildMockBook("loremp ipsum loremp ipsum", "John Smith", "loremp ipsum loremp ipsumloremp ipsum loremp ipsum loremp ipsum loremp ipsum", Set.of()));

        var resultList = bookRepository.findByAdvancedSearch("Histoire", "Samuel Jackson", "mockPublisher", "romance", 1980, 1910);

        Assertions.assertEquals(1, resultList.size());
        Assertions.assertTrue(resultList.contains(b3));
    }

    @Test
    public void findByAdvancedSearchTest_EachParameters() {
        var params = List.of(new String[] {"Histoire", null, null, null, null, null},
                            new String[] {null, "Sami", null, null, null, null},
                            new String[] {null, null, "mockPublisher", null, null, null},
                            new String[] {null, null, null, "romance", null, null},
                            new String[] {null, null, null, null, "1980", null},
                            new String[] {null, null, null, null, null, "1910"});
        var history = categoryRepository.save(new Category("Histoire"));
        var romance = categoryRepository.save(new Category("Romance"));
        var b1 =bookRepository.save(MockBookUtils.buildMockBook("Harry Potter", "Sami", "loremploremp ipsum loremp ipsum loremp ipsum loremp ipsum  ipsum", Set.of()));
        var b2 = bookRepository.save( MockBookUtils.buildMockBook("Hunger Games", "Lionel", "Une histoire de fou avec un protagoniste qui s'appelle pas Potter.", Set.of(romance)));
        var b3 = bookRepository.save( MockBookUtils.buildMockBook("L'Histoire de France avec un grand H", "Samuel Jackson Jr", "Dans cet ouvrage S. Jackson Jr parle de la naissance de la france.", Set.of(romance)));
        var b4 = bookRepository.save( MockBookUtils.buildMockBook("loremp ipsum loremp ipsum", "Pascal Histoire", "loremp ipsum loremp ipsumloremp ipsum loremp ipsum loremp ipsum loremp ipsum", Set.of()));
        var b5 = bookRepository.save( MockBookUtils.buildMockBook("loremp ipsum loremp ipsum", "John Smith", "loremp ipsum loremp ipsumloremp ipsum loremp ipsum loremp ipsum loremp ipsum", Set.of()));

        var results = List.of(List.of(b3), List.of(b1), List.of(b1, b2,b3,b4,b5), List.of(b2, b3), List.of(b1, b2,b3,b4,b5), List.of(b1, b2,b3,b4,b5));
        for (int i = 0; i < params.size(); i++) {
            System.out.println("Iteration : " + i);
            var p = params.get(i);
            var r = results.get(i);
            var before = p[4] == null ? null : Integer.parseInt(p[4]);
            var after = p[5] == null ? null : Integer.parseInt(p[5]);
            var resultList = bookRepository.findByAdvancedSearch(p[0], p[1], p[2], p[3], before,after);

            System.out.println("Result : " + resultList);
            System.out.println("Expected : " + r);
            Assertions.assertEquals(r.size(), resultList.size());
            Assertions.assertTrue(resultList.containsAll(r));
        }
    }
}
