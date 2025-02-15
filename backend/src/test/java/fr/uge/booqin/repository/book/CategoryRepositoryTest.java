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
import java.util.stream.StreamSupport;

@DataJpaTest
public class CategoryRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;
    @Autowired
    private CategoryRepository categoryRepository;

    @BeforeEach
    public void setup() {
        categoryRepository.deleteAll(); // delete all data so we perform tests only on our test categories
    }

    @Test
    public void findByNameReturnsValidResultTest() {
        var history = categoryRepository.save(new Category("History"));
        var romance = categoryRepository.save(new Category("Romance"));
        var result = categoryRepository.findByName("History");
        Assertions.assertTrue(result.isPresent());
        Assertions.assertEquals(history, result.get());
    }

    @Test
    public void findByNameReturnsEmptyOptionalTest() {
        var history = categoryRepository.save(new Category("History"));
        var romance = categoryRepository.save(new Category("Romance"));
        var result = categoryRepository.findByName("Action");
        Assertions.assertTrue(result.isEmpty());
    }

    @Test
    public void findByNameNotMatchDifferentCaseTest() {
        var history = categoryRepository.save(new Category("History"));
        var romance = categoryRepository.save(new Category("Romance"));
        var result = categoryRepository.findByName("history");
        Assertions.assertTrue(result.isEmpty());
    }

    @Test
    public void findByNameContainingIgnoreCaseReturnsValidResultTest() {
        var history = categoryRepository.save(new Category("History"));
        var romance = categoryRepository.save(new Category("Romance"));
        var result = categoryRepository.findByNameContainingIgnoreCase("History");
        Assertions.assertTrue(result.isPresent() && result.get().equals(history));
    }

    @Test
    public void findByNameContainingIgnoreCaseReturnsEmptyOptionalTest() {
        var history = categoryRepository.save(new Category("History"));
        var romance = categoryRepository.save(new Category("Romance"));
        var result = categoryRepository.findByNameContainingIgnoreCase("Action");
        Assertions.assertTrue(result.isEmpty());
    }

    @Test
    public void findByNameContainingIgnoreCaseReturnsValidResultAndIgnoreCaseTest() {
        var history = categoryRepository.save(new Category("French History"));
        var romance = categoryRepository.save(new Category("Romance"));
        var result = categoryRepository.findByNameContainingIgnoreCase("history");
        Assertions.assertTrue(result.isPresent() && result.get().equals(history));
    }

}
