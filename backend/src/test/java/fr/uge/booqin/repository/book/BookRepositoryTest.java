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

    private Book buildMockBook(String title, String author, String description, Set<String> categories) {
        return new Book(title, new Author(author), description, "mockISBN", "mockPublisher", 1915, 78, null, categories.stream().map(Category::new).collect(Collectors.toSet()));
    }

    private Book fromAuthor(String authorName) {
        return buildMockBook("lorem Ipsum", authorName, "loremp ipsofihldbhgytcf lk,pnbuvyctctfvgh", Set.of());
    }

    private Book withCategories(Set<String> categories) {
        return buildMockBook("lorem Ipsum", "John Smith", "lorem ipsum vubdosnifjosbghjn", categories);
    }

    @BeforeEach
    public void populateTestData() {
        bookRepository.deleteAll(); // delete all data so we perform tests only on our test books
    }

    @Test
    public void findByGlobalSearchTest() {
        var b1 =buildMockBook("Harry Potter", "Sami", "loremploremp ipsum loremp ipsum loremp ipsum loremp ipsum  ipsum", Set.of("Romance", "Histoire"));
        var b2 = buildMockBook("Hunger Games", "Lionel", "Une histoire de fou avec un protagoniste qui s'appelle pas Potter.", Set.of("Romance", "Histoire"));
        var testBooks = List.of(b1, b2);
        bookRepository.saveAll(testBooks);
        var books =  bookRepository.findByGlobalSearch("Potter");
    }

    @Test
    public void findByAuthor_NameIsLikeIgnoreCaseTest() {
        var b1 = bookRepository.save(fromAuthor("Samuel jackson Jr"));
        var b2 = bookRepository.save(fromAuthor("Jackson"));
        var b3 = bookRepository.save(fromAuthor("John Smith"));
        var resultList = StreamSupport.stream(bookRepository.findByAuthor_NameIsLikeIgnoreCase("%Jackson%").spliterator(), false).toList();
        Assertions.assertEquals(2, resultList.size());
        Assertions.assertTrue(resultList.containsAll(List.of(b1, b2)));
    }

    @Test
    public void findByCategoriesContainingCategoryNameIgnoreCaseTest() {
        var b1 = bookRepository.save( withCategories(Set.of()));
        var b2 = bookRepository.save(withCategories(Set.of("Romance", "Histoire")));
        var b3 = bookRepository.save(withCategories(Set.of("Romance")));
        var b4 = bookRepository.save(withCategories(Set.of("histoire")));
        var cat = categoryRepository.findByName("Histoire");
        var resultList = StreamSupport.stream(bookRepository.findByCategoriesContainingCategory(cat).spliterator(), false).toList();
        Assertions.assertEquals(2, resultList.size());
        Assertions.assertTrue(resultList.containsAll(List.of(b2, b4)));
    }

    @Test
    public void findByNameIsLikeIgnoreCase() {

    }
}
