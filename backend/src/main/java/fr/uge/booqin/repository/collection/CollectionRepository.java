package fr.uge.booqin.repository.collection;

import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface CollectionRepository extends CrudRepository<BookCollection, Long> {

    public List<BookCollection> findByTitleContainingIgnoreCaseAndVisibleTrue(String title);

    public Set<BookCollection> findAllByUserUsername(String username);

    @Query("SELECT c FROM BookCollection c LEFT JOIN FETCH c.user WHERE c.id = :id")
    public Optional<BookCollection> findById(Long id);

    @Query("SELECT c FROM BookCollection c LEFT JOIN FETCH c.books LEFT JOIN FETCH c.user LEFT JOIN FETCH c.owner WHERE c.id = :id")
    public Optional<BookCollection> findByIdFetchBooksAndUser(Long id);

    @Query("SELECT c FROM BookCollection c LEFT JOIN FETCH c.books WHERE c.id = :id")
    public Optional<BookCollection> findByIdFetchBooks(Long id);

    @Query("SELECT c FROM BookCollection c LEFT JOIN FETCH c.books WHERE c.user.username = :username")
    public Set<BookCollection> findAllByUserUsernameFetchBooks(String username);

    /// Finds all collections that contain a specific book.
    ///
    /// @param book The book whose collections are being retrieved.
    /// @return A set of `BookCollection` entities containing the book.
    @Query("SELECT c FROM BookCollection c LEFT JOIN FETCH c.books WHERE :book MEMBER OF c.books")
    Set<BookCollection> findCollectionsContainingBook(Book book);

    List<BookCollection> findByTitleContainingIgnoreCase(String title);

    @Query("SELECT c FROM BookCollection c LEFT JOIN FETCH c.followers WHERE c.id = :id")
    public Optional<BookCollection> findByIdFetchFollowers(Long id);


}