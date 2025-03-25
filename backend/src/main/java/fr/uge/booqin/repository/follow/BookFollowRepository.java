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

/**
 * Repository for managing and querying book follow data in the database.
 * This repository provides various methods to retrieve and manipulate
 * data related to which books a user is following.
 */
@Repository
public interface BookFollowRepository extends CrudRepository<BookFollow, CompositeKeyUser> {

    /**
     * Retrieves all BookFollow entries for a specific user.
     *
     * @param user The user whose followed books are to be retrieved
     * @return A list of BookFollow objects for the given user
     */
    List<BookFollow> findAllByUser(User user);

    /**
     * Checks if a user is following a book with a specific entity ID.
     *
     * @param follower The user following the book
     * @param entityId The ID of the book being followed
     * @return True if the user is following the book with the given entity ID, otherwise false
     */
    boolean existsByUserAndEntityId(User follower, Long entityId);


    /**
     * Retrieves all books followed by a user, with additional fetch of related entities such as authors and categories.
     *
     * @param username The username of the user whose followed books are to be retrieved
     * @return A list of books followed by the user, with their associated authors and categories
     */
    @Query("SELECT bf.entity FROM BookFollow bf LEFT JOIN FETCH bf.entity.author LEFT JOIN FETCH bf.entity.categories WHERE bf.user.username = :username")
    List<Book> findAllEntityByUser(@Param("username") String username); //LazyBase64BookDTO



    /**
     * Retrieves all BookFollow entries for a specific user, with additional fetch of user and book entity.
     *
     * @param username The username of the user whose followed books are to be retrieved
     * @return A list of BookFollow objects for the given user, with their associated books
     */
    @Query("SELECT uf FROM BookFollow uf LEFT JOIN FETCH uf.user LEFT JOIN FETCH uf.entity WHERE uf.user.username = :username")
    List<BookFollow> findAllFollowingBooks(@Param("username") String username);


    /**
     * Retrieves a BookFollow entry by user and followed book.
     *
     * @param username The username of the user
     * @param followed The book being followed
     * @return The BookFollow object representing the user's follow of the given book
     */
    @Query("SELECT uf FROM BookFollow uf WHERE uf.user.username = :username AND uf.entity = :followed")
    BookFollow findByUserAndEntity(@Param("username") String username, @Param("followed") Book followed);


    /**
     * Retrieves all BookFollow entries for a specific book.
     *
     * @param book The book whose followers are to be retrieved
     * @return A list of BookFollow objects for the given book
     */
    List<BookFollow> findAllByEntity(Book book);
}
