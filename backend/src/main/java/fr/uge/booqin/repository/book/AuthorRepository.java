package fr.uge.booqin.repository.book;

import fr.uge.booqin.hibernate.entity.book.Author;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/// Repository interface for managing {@link Author} entities.
/// This interface provides CRUD operations on authors, including a custom methods.
@Repository
public interface AuthorRepository extends CrudRepository<Author, Long> {

    /// Finds an author by their name, ignoring case.
    ///
    /// @param name The name of the author to find.
    /// @return An `Optional<Author>` containing the author if found.
    Optional<Author> findByNameIgnoreCase(String name);

    List<Author> findByNameContainingIgnoreCase(String name);

    @Query("SELECT a FROM Author a LEFT JOIN FETCH a.books WHERE a.id = :id")
    Optional<Author> findByIdFetchBooks(long id);
}
