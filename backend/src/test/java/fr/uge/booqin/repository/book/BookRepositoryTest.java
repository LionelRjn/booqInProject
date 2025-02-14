package fr.uge.booqin.repository.book;

import fr.uge.booqin.hibernate.entity.book.Author;
import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.book.Category;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@DataJpaTest
public class BookRepositoryTest {
    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private TestEntityManager entityManager;
    @Autowired
    private CategoryRepository categoryRepository;

    private Book buildMockBook(String title, String author, String description, Set<Category> categories) {
        return new Book(title, new Author(author), description, "mockISBN", "mockPublisher", 1915, 78, null, categories);
    }

    private Book fromName(String title) {
        return buildMockBook(title, "John Smith", "loremp ipsofihldbhgytcf lk,pnbuvyctctfvgh", Set.of());
    }

    private Book fromAuthor(String authorName) {
        return buildMockBook("lorem Ipsum", authorName, "loremp ipsofihldbhgytcf lk,pnbuvyctctfvgh", Set.of());
    }

    private Book withCategories(Set<Category> categories) {
        return buildMockBook("lorem Ipsum", "John Smith", "lorem ipsum vubdosnifjosbghjn", categories);
    }

    @BeforeEach
    public void setup() {
        bookRepository.deleteAll(); // delete all data so we perform tests only on our test books
    }

    @Test
    public void findByGlobalSearchTest() {
        var history = categoryRepository.save(new Category("Histoire"));
        var romance = categoryRepository.save(new Category("Romance"));
        var b1 =bookRepository.save(buildMockBook("Harry Potter", "Sami", "loremploremp ipsum loremp ipsum loremp ipsum loremp ipsum  ipsum", Set.of(romance, history)));
        var b2 = bookRepository.save( buildMockBook("Hunger Games", "Lionel", "Une histoire de fou avec un protagoniste qui s'appelle pas Potter.", Set.of(romance)));
        var b3 = bookRepository.save( buildMockBook("L'Histoire de France avec un grand H", "Samuel Jackson Jr", "Dans cet ouvrage S. Jackson Jr parle de la naissance de la france.", Set.of()));
        var b4 = bookRepository.save( buildMockBook("loremp ipsum loremp ipsum", "Pascal Histoire", "loremp ipsum loremp ipsumloremp ipsum loremp ipsum loremp ipsum loremp ipsum", Set.of()));
        var b5 = bookRepository.save( buildMockBook("loremp ipsum loremp ipsum", "John Smith", "loremp ipsum loremp ipsumloremp ipsum loremp ipsum loremp ipsum loremp ipsum", Set.of()));

        var resultList = StreamSupport.stream(bookRepository.findByGlobalSearch("Histoire").spliterator(), false).toList();

        resultList.forEach(res -> System.out.println(res.getAuthor().getName()));
        Assertions.assertEquals(3, resultList.size());
        Assertions.assertTrue(resultList.containsAll(List.of(b1, b3, b4)));
    }

    @Test
    public void findByAuthor_NameContainingIgnoreCaseTest() {
        var b1 = bookRepository.save(fromAuthor("Samuel jackson Jr"));
        var b2 = bookRepository.save(fromAuthor("Jackson"));
        var b3 = bookRepository.save(fromAuthor("John Smith"));
        var resultList = StreamSupport.stream(bookRepository.findByAuthor_NameContainingIgnoreCase("Jackson").spliterator(), false).toList();
        Assertions.assertEquals(2, resultList.size());
        Assertions.assertTrue(resultList.containsAll(List.of(b1, b2)));
    }

    @Test
    public void findByCategoriesIsContainingTest() {
        var history = categoryRepository.save(new Category("History"));
        var romance = categoryRepository.save(new Category("Romance"));
        var b1 = bookRepository.save( withCategories(Set.of()));
        var b2 = bookRepository.save(withCategories(Set.of(romance, history)));
        var b3 = bookRepository.save(withCategories(Set.of(romance)));
        var b4 = bookRepository.save(withCategories(Set.of(history)));
        var resultList = StreamSupport.stream(bookRepository.findByCategoriesIsContaining(history).spliterator(), false).toList();
        Assertions.assertEquals(2, resultList.size());
        Assertions.assertTrue(resultList.containsAll(List.of(b2, b4)));
    }

    @Test
    public void findByNameContainingIgnoreCaseTest() {
        var b1 = bookRepository.save(fromName("Harry Potter"));
        var b2 = bookRepository.save(fromName("harry potter"));
        var b3 = bookRepository.save(fromName("Glee"));
        var b4 = bookRepository.save(fromName("Les aventures de Harry Potter vol.3"));
        var b5 = bookRepository.save(fromName("Les aventures de harry potter vol.4"));
        var b6 = bookRepository.save(fromName("Les aventures de harrypotter vol.5"));

        var resultList = StreamSupport.stream(bookRepository.findByNameContainingIgnoreCase("Harry Potter").spliterator(), false).toList();
        Assertions.assertEquals(4, resultList.size());
        Assertions.assertTrue(resultList.containsAll(List.of(b1, b2, b4, b5)));


    }
}
