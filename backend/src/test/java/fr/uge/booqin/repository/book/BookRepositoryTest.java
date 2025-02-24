package fr.uge.booqin.repository.book;

import fr.uge.booqin.hibernate.entity.book.Category;
import fr.uge.booqin.utils.MockBookUtils;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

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
    public void shouldFindBookByIsbn() {
        var book = MockBookUtils.buildMockBook("Spring Boot", "Craig Walls", null, Set.of(new Category("Programming"), new Category("Spring Framework")));
        var savedBook = entityManager.persist(book);

        var foundBook = bookRepository.findByIsbn("9781617292545");

        Assertions.assertTrue(foundBook.isPresent());
        Assertions.assertEquals(savedBook.getIsbn(), foundBook.get().getIsbn());
    }

    @Test
    public void shouldReturnEmptyWhenBookDoesNotExistByIsbn() {
        var foundBook = bookRepository.findByIsbn("0000000000000");

        Assertions.assertTrue(foundBook.isEmpty());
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
    public void findByNameContainingIgnoreCaseTest() {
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
}
