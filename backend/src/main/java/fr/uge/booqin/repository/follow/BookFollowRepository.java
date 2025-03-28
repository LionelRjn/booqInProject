package fr.uge.booqin.repository.follow;

import fr.uge.booqin.hibernate.entity.CompositeKeyUser;
import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.follow.BookFollow;
import fr.uge.booqin.hibernate.entity.user.User;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/// <summary>
/// The `BookFollowRepository` interface manages database operations for book follow relationships.
/// </summary>
@Repository
public interface BookFollowRepository extends CrudRepository<BookFollow, CompositeKeyUser> {

  /// <summary>
  /// Checks if a user is following a specific book.
  /// </summary>
  boolean existsByUserAndEntityId(User follower, Long entityId);

  /// <summary>
  /// Retrieves all books followed by a user with their complete details.
  /// </summary>
  @Query("SELECT bf.entity FROM BookFollow bf LEFT JOIN FETCH bf.entity.author LEFT JOIN FETCH bf.entity.categories WHERE bf.user.username = :username")
  List<Book> findAllEntityByUser(@Param("username") String username);

  /// <summary>
  /// Retrieves complete BookFollow relationships for a user.
  /// </summary>
  @Query("SELECT uf FROM BookFollow uf LEFT JOIN FETCH uf.user LEFT JOIN FETCH uf.entity WHERE uf.user.username = :username")
  List<BookFollow> findAllFollowingBooks(@Param("username") String username);

  /// <summary>
  /// Finds a specific BookFollow relationship between a user and a book.
  /// </summary>
  @Query("SELECT uf FROM BookFollow uf WHERE uf.user.username = :username AND uf.entity = :followed")
  BookFollow findByUserAndEntity(@Param("username") String username, @Param("followed") Book followed);

  /// <summary>
  /// Retrieves all BookFollow relationships for a specific book.
  /// </summary>
  List<BookFollow> findAllByEntity(Book book);
}