package fr.uge.booqin.repository.book;

import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.book.Category;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/// Repository interface for managing {@link Book} entities.
/// This interface provides CRUD operations on books.
@Repository
public interface BookRepository extends CrudRepository<Book, Long> {

    /// Finds a book by a unique combination of title, publisher, author name, and published year, ignoring case.
    ///
    /// @param title The title of the book.
    /// @param publisher The publisher of the book.
    /// @param authorName The author's name.
    /// @return An `Optional<Book>` containing the book if found.
    @Query("""
        SELECT b
        FROM Book b
        LEFT JOIN FETCH b.author
        WHERE b.publishedYear = :publishedYear
            AND LOWER(b.title) = LOWER(:title)
            AND LOWER(b.publisher) = LOWER(:publisher)
            AND LOWER(b.author.name) = LOWER(:authorName)
    """)
    Optional<Book> findByUniqueCombination(
            @Param("title") String title,
            @Param("publisher") String publisher,
            @Param("authorName") String authorName,
            @Param("publishedYear") int publishedYear
    );

    /// Finds a book by its ISBN.
    ///
    /// @param isbn10 The ISBN10 of the book.
    /// @param isbn13 The ISBN13 of the book.
    /// @return An `Optional<Book>` containing the book if found.
    @Query("""
        SELECT b
        FROM Book b
        LEFT JOIN FETCH b.author
        WHERE b.isbn10 = :isbn10
            OR b.isbn13 = :isbn13
    """)
    Optional<Book> findByIsbn(String isbn10, String isbn13);

    /// Finds a book by its ISBN.
    ///
    /// @param isbn The ISBN of the book.
    /// @return An `Optional<Book>` containing the book if found.
    @Query("""
        SELECT b
        FROM Book b
        LEFT JOIN FETCH b.author
        WHERE b.isbn10 = :isbn
            OR b.isbn13 = :isbn
    """)
    Optional<Book> findByIsbn(String isbn);

    @Query("""
    SELECT b
    FROM Book b
    LEFT JOIN FETCH b.categories
    LEFT JOIN FETCH b.author
    WHERE LOWER(b.author.name) LIKE LOWER(CONCAT('%', :search, '%'))
       OR LOWER(b.title) LIKE LOWER(CONCAT('%', :search, '%'))
       OR EXISTS (
            SELECT 1
            FROM Category cat
            WHERE cat MEMBER OF b.categories
              AND LOWER(cat.name) LIKE LOWER(CONCAT('%', :search, '%'))
       )
    """)
    List<Book> findByGlobalSearch(String search);

    List<Book> findByAuthor_NameContainingIgnoreCase(String authorName);

    List<Book> findByCategoriesIsContaining(Category category);

    List<Book> findByTitleContainingIgnoreCase(String title);

    /// <summary>
    /// Recherche des livres en fonction de critères de recherche avancés.
    /// Cette méthode effectue une requête complexe pour filtrer les livres en fonction de plusieurs paramètres optionnels.
    /// </summary>
    /// <param name="title">Le titre du livre à rechercher (insensible à la casse). Si null, ce critère est ignoré.</param>
    /// <param name="authorName">Le nom de l'auteur du livre à rechercher (insensible à la casse). Si null, ce critère est ignoré.</param>
    /// <param name="publisher">L'éditeur du livre à rechercher (insensible à la casse). Si null, ce critère est ignoré.</param>
    /// <param name="category">La catégorie du livre à rechercher (insensible à la casse). Si null, ce critère est ignoré.</param>
    /// <param name="publishedBefore">L'année maximale de publication du livre. Si null, ce critère est ignoré.</param>
    /// <param name="publishedAfter">L'année minimale de publication du livre. Si null, ce critère est ignoré.</param>
    /// <returns>
    /// Une liste de livres correspondant aux critères de recherche spécifiés.
    /// Si aucun critère n'est fourni, tous les livres sont retournés.
    /// </returns>
    @Query("""
        SELECT b from Book b LEFT JOIN FETCH b.author LEFT JOIN FETCH b.categories
        where (:title is null or LOWER(b.title) LIKE LOWER(CONCAT('%', :title, '%')))
        AND (:authorName is null or LOWER(b.author.name) LIKE LOWER(CONCAT('%',:authorName, '%')))
        AND (:publisher is null or LOWER(b.publisher) LIKE LOWER(CONCAT('%',:publisher, '%')))
        AND (:publishedBefore is null or b.publishedYear <= :publishedBefore)
        AND (:publishedAfter is null or b.publishedYear >= :publishedAfter)
        AND (:category is null or EXISTS (
            SELECT 1
            FROM Category cat
            WHERE cat MEMBER OF b.categories
              AND LOWER(cat.name) LIKE LOWER(CONCAT('%', :category, '%'))
       ))
    """)
    List<Book> findByAdvancedSearch(String title, String authorName, String publisher, String category, Integer publishedBefore, Integer publishedAfter);

    /// Finds all books that were inserted into the database on or after a given date.
    ///
    /// @param dateThreshold The threshold date for finding recently inserted books.
    /// @return A set of books inserted on or after the given date.
    @Query("SELECT b FROM Book b WHERE b.insertionDate >= :dateThreshold")
    Set<Book> findByDateAddedAfter(LocalDateTime dateThreshold);

    /// Retrieves a book by its ID, ensuring categories and author are fetched.
    ///
    /// @param id The ID of the book to retrieve.
    /// @return An `Optional<Book>` containing the book if found.
    @Query("SELECT b FROM Book b LEFT JOIN FETCH b.categories LEFT JOIN FETCH b.author WHERE b.id= :id")
    Optional<Book> findByIdFetchCategoriesAndAuthor(long id);
}