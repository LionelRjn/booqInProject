package fr.uge.booqin.repository.book;

import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.book.Category;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/// Repository interface for managing {@link Category} entities.
/// This interface provides CRUD operations for book categories.
@Repository
public interface CategoryRepository extends CrudRepository<Category, Long> {

    /// Finds a category by its name, ignoring case.
    ///
    /// @param name The name of the category to find.
    /// @return An `Optional<Category>` containing the category if found.
    Optional<Category> findByNameIgnoreCase(String name);

    Optional<Category> findByNameContainingIgnoreCase(String name);

    List<Category> findAllByBooksContaining(Book book); // book deletion (testing)
}
