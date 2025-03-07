package fr.uge.booqin.repository.book;

import fr.uge.booqin.hibernate.entity.book.Author;
import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.OptionalLong;

/// Repository interface for managing {@link Author} entities.
/// This interface provides CRUD operations on authors, including a custom methods.
@Repository
public interface AuthorRepository extends CrudRepository<Author, Long> {

    /// Finds an author by their name, ignoring case.
    ///
    /// @param name The name of the author to find.
    /// @return An `Optional<Author>` containing the author if found.
    Optional<Author> findByNameIgnoreCase(String name);

    /// Finds an author's book collection, including the books within it.
    ///
    /// @param author The name of the author.
    /// @return An `Optional<BookCollection>` containing the collection if found.
    @Query("SELECT c FROM BookCollection c LEFT JOIN FETCH c.books WHERE c.user IS NULL AND c.title = concat(:author, ' books')")
    Optional<BookCollection> findAuthorCollectionFetchBooks(String author);

    /// Finds the ID of an author's book collection.
    ///
    /// @param author The name of the author.
    /// @return An `Optional<Long>` containing the collection ID if found.
    @Query("SELECT c.id FROM BookCollection c WHERE c.user IS NULL AND c.title = concat(:author, ' books')")
    Optional<Long> findAuthorCollectionId(String author);
}
