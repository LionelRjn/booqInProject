package fr.uge.booqin.service.book;

import fr.uge.booqin.hibernate.entity.book.Category;
import fr.uge.booqin.repository.book.CategoryRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceUnit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.Optional;

@Service
public class CategoryService {
    private final CategoryRepository categoryRepository;
    @PersistenceUnit
    private final EntityManagerFactory emf;
    @PersistenceContext
    private final EntityManager em;

    public CategoryService(CategoryRepository categoryRepository, EntityManagerFactory emf, EntityManager em) {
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
    public Optional<Category> findByName(String name) {
        return categoryRepository.findByName(name);
    }
}
