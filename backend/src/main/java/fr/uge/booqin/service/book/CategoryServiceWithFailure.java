package fr.uge.booqin.service.book;

import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.book.Category;
import fr.uge.booqin.repository.book.CategoryRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceUnit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Objects;

@Service
public class CategoryServiceWithFailure {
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
    public CategoryServiceWithFailure(CategoryRepository categoryRepository, EntityManagerFactory emf, EntityManager em) {
        this.categoryRepository = Objects.requireNonNull(categoryRepository);
        this.emf = Objects.requireNonNull(emf);
        this.em = Objects.requireNonNull(em);
    }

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
    public Category insertBookInCategory(String categoryName, Book book) {
        var category = categoryRepository.findByNameIgnoreCase(categoryName).orElseThrow(() -> new IllegalStateException("Category name '" + categoryName + "' not found"));
        category.getBooks().add(book);
        return category;
    }

    @Transactional
    public Category insertBooksInCategory(String categoryName, Collection<Book> books) {
        var category = categoryRepository.findByNameIgnoreCase(categoryName).orElseThrow(() -> new IllegalStateException("Category name '" + categoryName + "' not found"));
        category.getBooks().addAll(books);
        return category;
    }
}
