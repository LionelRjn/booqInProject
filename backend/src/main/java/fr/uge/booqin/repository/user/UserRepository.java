package fr.uge.booqin.repository.user;

import fr.uge.booqin.hibernate.entity.user.User;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Repository for managing and querying user data in the database.
 * This repository provides various methods for retrieving and managing users
 * with their associated collections, liked collections, following users, loans, and more.
 */
@Repository
public interface UserRepository extends CrudRepository<User, Long> {

    /**
     * Finds users whose usernames contain the given string, ignoring case.
     *
     * @param username The substring to search for in usernames
     * @return A list of users whose usernames contain the specified string (case-insensitive)
     */
    List<User> findByUsernameContainingIgnoreCase(String username);

    /**
     * Finds a user by their email address.
     *
     * @param mail The email address of the user
     * @return An optional containing the user, if found, or empty if no user exists with the provided email
     */
    Optional<User> findByEmail(String mail);

    /**
     * Finds a user by their username, fetching associated collections and liked collections.
     *
     * @param username The username of the user to retrieve
     * @return An optional containing the user, if found, or empty if no user exists with the provided username
     */
    @Query("SELECT u FROM User u LEFT JOIN FETCH u.collections LEFT JOIN FETCH u.likedCollection WHERE u.username = :username")
    Optional<User> findByUsernameFetchCollections(String username);

    /**
     * Finds a user by their username, ignoring case.
     *
     * @param username The username of the user to retrieve (case-insensitive)
     * @return An optional containing the user, if found, or empty if no user exists with the provided username
     */
    Optional<User> findByUsernameIgnoreCase(String username);


    /**
     * Finds a user by their username, fetching associated liked collections.
     *
     * @param username The username of the user to retrieve
     * @return An optional containing the user, if found, or empty if no user exists with the provided username
     */
    @Query("SELECT u FROM User u LEFT JOIN FETCH u.likedCollection WHERE u.username = :username")
    Optional<User> findByUsernameFetchLikedCollection(String username);

    /**
     * Finds a user by their username, fetching associated following users and address.
     *
     * @param username The username of the user to retrieve
     * @return An optional containing the user, if found, or empty if no user exists with the provided username
     */
    @Query("""
    SELECT u FROM User u
    LEFT JOIN FETCH u.followingUsers
    LEFT JOIN FETCH u.address
    WHERE u.username = :username
""")
    Optional<User> findByUsername(@Param("username") String username);


    /**
     * Finds a user by their ID, fetching associated collections.
     *
     * @param id The ID of the user to retrieve
     * @return An optional containing the user, if found, or empty if no user exists with the provided ID
     */
    @Query("SELECT u FROM User u LEFT JOIN FETCH u.collections WHERE u.id = :id")
    Optional<User> findUserWithCollections(@Param("id") Long id);

    /**
     * Finds a user by their ID, fetching associated loans given.
     *
     * @param id The ID of the user to retrieve
     * @return An optional containing the user, if found, or empty if no user exists with the provided ID
     */
    @Query("SELECT u FROM User u LEFT JOIN FETCH u.loansGiven WHERE u.id = :id")
    Optional<User> findUserWithLoan(@Param("id") Long id);

    /**
     * Finds the owner of a book by its ID.
     *
     * @param bookId The ID of the book to find the owner of
     * @return An optional containing the user who owns the book, if found, or empty if no owner exists for the book
     */
    @Query("SELECT lb.owner FROM LoanableBook lb WHERE lb.book.id = :bookId")
    Optional<User> findOwnerOfBook(@Param("bookId") Long bookId);

}
