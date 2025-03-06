package fr.uge.booqin.service.book;

import fr.uge.booqin.hibernate.entity.book.Category;
import fr.uge.booqin.repository.book.CategoryRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceUnit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/// A service for managing book categories, including retrieval and insertion.
///
/// @see CategoryRepository for managing book categories.
/// @see Category
@Service
public class CategoryService {
    private final CategoryRepository categoryRepository;
    @PersistenceUnit
    private final EntityManagerFactory emf;
    @PersistenceContext
    private final EntityManager em;

    /// Initializes the category service with necessary dependencies.
    ///
    /// @param categoryRepository The repository for category management.
    /// @param emf The entity manager factory.
    /// @param em The entity manager for database interactions.
    public CategoryService(CategoryRepository categoryRepository, EntityManagerFactory emf, EntityManager em) {
        this.categoryRepository = Objects.requireNonNull(categoryRepository);
        this.emf = Objects.requireNonNull(emf);
        this.em = Objects.requireNonNull(em);
    }

    /// Retrieves an existing category by name or inserts a new one if not found.
    ///
    /// @param name The name of the category.
    /// @return The existing or newly created `Category` entity.
    @Transactional
    public Category getOrInsertCategory(String name) {
        return categoryRepository.findByNameIgnoreCase(name)
                .orElseGet(() -> {
                    var newCategory = new Category(name);
                    em.persist(newCategory);
                    return newCategory;
                });
    }

    @Transactional
    public Set<Category> registerCategoriesByName(Set<String> categories) {
        var persistedCategories = new HashSet<Category>();
        for (var categoryName : categories) {
            var nameSanitized = categoryName.trim().toUpperCase();
            var category = getOrInsertCategory(nameSanitized);
            persistedCategories.add(category);
        }
        return persistedCategories;
    }

    /// Retrieves a category by its exact name.
    ///
    /// @param name The name of the category.
    /// @return An `Optional<Category>` containing the category if found.
    @Transactional
    public Optional<Category> findByName(String name) {
        return categoryRepository.findByName(name);
    }
}
