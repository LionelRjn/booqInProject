package fr.uge.booqin.service.book;

import fr.uge.booqin.hibernate.entity.book.Category;
import fr.uge.booqin.repository.book.CategoryRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceUnit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/// A service for managing book categories.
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

    /// Finds a category by its name, ignoring case.
    ///
    /// @param name The name of the category.
    /// @return An `Optional<Category>` containing the category if found.
    /// @throws NullPointerException If `name` is null.
    @Transactional
    public Optional<Category> findByNameIgnoreCase(String name) {
        Objects.requireNonNull(name);
        return categoryRepository.findByNameIgnoreCase(name);
    }
}
