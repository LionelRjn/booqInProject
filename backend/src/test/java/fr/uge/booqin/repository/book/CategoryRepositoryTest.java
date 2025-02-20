package fr.uge.booqin.repository.book;

import fr.uge.booqin.hibernate.entity.book.Category;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

@DataJpaTest
public class CategoryRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;
    @Autowired
    private CategoryRepository categoryRepository;

    @Test
    public void shouldFindCategoryByNameIgnoreCase() {
        var savedCategory = categoryRepository.save(new Category("Programming"));
        var foundCategory = categoryRepository.findByNameIgnoreCase("programming");

        Assertions.assertTrue(foundCategory.isPresent());
        Assertions.assertEquals(savedCategory.getName(), foundCategory.orElseThrow().getName());
    }

    @Test
    void shouldReturnEmptyWhenCategoryDoesNotExist() {
        var foundCategory = categoryRepository.findByNameIgnoreCase("Unknown Category");

        Assertions.assertTrue(foundCategory.isEmpty());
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
