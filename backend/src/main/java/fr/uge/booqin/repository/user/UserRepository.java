package fr.uge.booqin.repository.user;

import fr.uge.booqin.hibernate.entity.user.User;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/// Repository for managing user data.
///
/// Provides methods for:
/// - Searching users by various criteria
/// - Loading associations (collections, likes, follows)
/// - Managing relationships between users and books
@Repository
public interface UserRepository extends CrudRepository<User, Long> {

    /// Searches users by partial username (case insensitive).
    /// @param username Partial username to search for
    /// @return List of matching users
    List<User> findByUsernameContainingIgnoreCase(String username);

    /// Finds a user by email.
    /// @param mail User's email address
    /// @return Optional containing the user if found
    Optional<User> findByEmail(String mail);


    /// Finds a user by exact username with their collections and likes.
    /// @param username Exact username
    /// @return Optional containing the user with their associations
    @Query("SELECT u FROM User u LEFT JOIN FETCH u.collections LEFT JOIN FETCH u.likedCollection WHERE u.username = :username")
    Optional<User> findByUsernameFetchCollections(String username);

    /// Finds a user by username (case insensitive).
    /// @param username Username (case insensitive)
    /// @return Optional containing the user if found
    Optional<User> findByUsernameIgnoreCase(String username);


    /// Finds a user by exact username with their liked collections.
    /// @param username Exact username
    /// @return Optional containing the user with their likes
    @Query("SELECT u FROM User u LEFT JOIN FETCH u.likedCollection WHERE u.username = :username")
    Optional<User> findByUsernameFetchLikedCollection(String username);

    /// Finds a user by exact username with their follows and address.
    /// @param username Exact username
    /// @return Optional containing the user with their associations
    @Query("""
    SELECT u FROM User u
    LEFT JOIN FETCH u.followingUsers
    LEFT JOIN FETCH u.address
    WHERE u.username = :username
""")
    Optional<User> findByUsername(@Param("username") String username);

    /// Finds a user by ID with their collections.
    /// @param id User ID
    /// @return Optional containing the user with their collections
    @Query("SELECT u FROM User u LEFT JOIN FETCH u.collections WHERE u.id = :id")
    Optional<User> findUserWithCollections(@Param("id") Long id);


}
