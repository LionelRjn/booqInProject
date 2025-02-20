package fr.uge.booqin.repository.book;

import fr.uge.booqin.hibernate.entity.book.Category;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/// Repository interface for managing {@link Category} entities.
/// This interface provides CRUD operations for book categories, including a custom methods.
@Repository
public interface CategoryRepository extends CrudRepository<Category, Long> {

    Optional<Category> findByName(String name);

    /// Finds a category by its name, ignoring case.
    ///
    /// @param name The name of the category to find.
    /// @return An `Optional<Category>` containing the category if found.
    Optional<Category> findByNameIgnoreCase(String name);

    Optional<Category> findByNameContainingIgnoreCase(String name);
}
