package fr.uge.booqin.service.book;

import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.book.Category;
import fr.uge.booqin.repository.book.CategoryRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceUnit;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/// A service for managing book categories.
@Service
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final CategoryServiceWithFailure categoryServiceWithFailure;
    @PersistenceUnit
    private final EntityManagerFactory emf;
    @PersistenceContext
    private final EntityManager em;

    /// Initializes the category service with necessary dependencies.
    ///
    /// @param categoryRepository The repository for category management.
    /// @param emf The entity manager factory.
    /// @param em The entity manager for database interactions.
    public CategoryService(CategoryRepository categoryRepository, CategoryServiceWithFailure categoryServiceWithFailure, EntityManagerFactory emf, EntityManager em) {
        this.categoryRepository = Objects.requireNonNull(categoryRepository);
        this.categoryServiceWithFailure = Objects.requireNonNull(categoryServiceWithFailure);
        this.emf = Objects.requireNonNull(emf);
        this.em = Objects.requireNonNull(em);
    }

    /// Retrieves an existing category by name or inserts a new one if not found.
    ///
    /// @param name The name of the category.
    /// @return The existing or newly created `Category` entity.
    public Category getOrInsertCategory(String name) {
        Objects.requireNonNull(name);
        while (true) {
            try {
                return categoryServiceWithFailure.getOrInsertCategory(name);
            } catch (DataIntegrityViolationException e) {
                continue;
            }
        }
    }

    public Set<Category> registerCategoriesByName(Set<String> categories) {
        Objects.requireNonNull(categories);
        var persistedCategories = new HashSet<Category>();
        for (var categoryName : categories) {
            var category = getOrInsertCategory(categoryName);
            persistedCategories.add(category);
        }
        return persistedCategories;
    }

    /// Retrieves a category by its exact name.
    ///
    /// @param name The name of the category.
    /// @return An `Optional<Category>` containing the category if found.
    @Transactional
    Optional<Category> findByNameIgnoreCase(String name) {
        Objects.requireNonNull(name);
        return categoryRepository.findByNameIgnoreCase(name);
    }

    public Category insertBookInCategory(String category, Book book) {
        Objects.requireNonNull(book.getId());
        while (true) {
            try {
                return categoryServiceWithFailure.insertBookInCategory(category, book);
            } catch (OptimisticLockingFailureException e) {
                continue;
            }
        }
    }

    public Category insertBooksInAuthorCollection(String category, Collection<Book> books) {
        while (true) {
            try {
                return categoryServiceWithFailure.insertBooksInCategory(category, books);
            } catch (OptimisticLockingFailureException e) {
                continue;
            }
        }
    }
}
