package fr.uge.booqin.service.book;

import fr.uge.booqin.hibernate.entity.book.Category;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

@DataJpaTest
@Import({CategoryService.class, CategoryServiceWithFailure.class})
public class CategoryServiceTest {

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    public void testGetOrInsertCategoryShouldInsertWhenNotFound() {
        var categoryName = "Science";
        var category = categoryService.getOrInsertCategory(categoryName);

        Assertions.assertNotNull(category);
        Assertions.assertEquals(categoryName.trim().toUpperCase(), category.getName());

        var persistedCategory = entityManager.find(Category.class, category.getId());
        Assertions.assertNotNull(persistedCategory);
        Assertions.assertEquals(categoryName.trim().toUpperCase(), persistedCategory.getName());
    }

    @Test
    public void testConcurrentGetOrInsertCategory() throws InterruptedException {
        var categories = List.of("Science", "Nature", "Magic");
        var numThreads = 10;
        var threads = new ArrayList<Thread>(numThreads);
        IntStream.range(0, numThreads).forEach(i -> {
            var thread = new Thread(() -> {
                categories.forEach(category -> {
                    var persistedCategory = categoryService.getOrInsertCategory(category);
                    Assertions.assertNotNull(persistedCategory);
                    Assertions.assertEquals(category.trim().toUpperCase(), persistedCategory.getName());
                });
            });
            thread.start();
            threads.add(thread);
        });
        for (var thread : threads) {
            thread.join();
        }
        categories.forEach(category -> Assertions.assertTrue(categoryService.findByNameIgnoreCase(category).isPresent()));
    }

    @Test
    public void testGetOrInsertCategoryShouldReturnExistingCategory() {
        var categoryName = "History";
        var existingCategory = new Category(categoryName);
        entityManager.persist(existingCategory);

        var foundCategory = categoryService.getOrInsertCategory(categoryName);

        Assertions.assertNotNull(foundCategory);
        Assertions.assertEquals(existingCategory.getId(), foundCategory.getId());
    }
}

