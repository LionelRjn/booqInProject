package fr.uge.booqin.service.book;

import fr.uge.booqin.hibernate.entity.book.Category;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;

@DataJpaTest
@Import({CategoryService.class})
class CategoryServiceTest {

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void testGetOrInsertCategoryShouldInsertWhenNotFound() {
        var categoryName = "Science";
        var category = categoryService.getOrInsertCategory(categoryName);

        Assertions.assertNotNull(category);
        Assertions.assertEquals(categoryName, category.getName());

        var persistedCategory = entityManager.find(Category.class, category.getId());
        Assertions.assertNotNull(persistedCategory);
        Assertions.assertEquals(categoryName, persistedCategory.getName());
    }

    @Test
    void testGetOrInsertCategoryShouldReturnExistingCategory() {
        var categoryName = "History";
        var existingCategory = new Category(categoryName);
        entityManager.persist(existingCategory);

        var foundCategory = categoryService.getOrInsertCategory(categoryName);

        Assertions.assertNotNull(foundCategory);
        Assertions.assertEquals(existingCategory.getId(), foundCategory.getId());
    }

    @Test
    void testFindByNameShouldReturnCategoryIfExists() {
        var categoryName = "Technology";
        var category = new Category(categoryName);
        entityManager.persist(category);

        var foundCategory = categoryService.findByName(categoryName);

        Assertions.assertTrue(foundCategory.isPresent());
        Assertions.assertEquals(categoryName, foundCategory.get().getName());
    }

    @Test
    void testFindByNameShouldReturnEmptyIfNotFound() {
        var foundCategory = categoryService.findByName("NonExistingCategory");

        Assertions.assertTrue(foundCategory.isEmpty());
    }
}

