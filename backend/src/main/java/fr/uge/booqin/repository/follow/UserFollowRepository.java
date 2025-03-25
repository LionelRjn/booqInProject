package fr.uge.booqin.repository.follow;

import fr.uge.booqin.hibernate.entity.CompositeKeyUser;
import fr.uge.booqin.hibernate.entity.follow.UserFollow;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import fr.uge.booqin.hibernate.entity.user.User;

import java.util.List;
import java.util.Optional;

/**
 * Repository for managing and querying user follow data in the database.
 * This repository provides various methods to retrieve and manipulate
 * data related to which users are following other users and vice versa.
 */
@Repository
public interface UserFollowRepository extends CrudRepository<UserFollow, CompositeKeyUser> {

    /**
     * Checks if a user is following another user.
     *
     * @param follower The user who might be following another user
     * @param followed The user who might be followed
     * @return True if the follower is following the followed user, otherwise false
     */
    boolean existsByUserAndEntity(User follower, User followed);

    /**
     * Retrieves a UserFollow entry by user and followed user.
     *
     * @param username The username of the user who is following
     * @param followed The user being followed
     * @return The UserFollow object representing the relationship between the user and followed user
     */
    @Query("SELECT uf FROM UserFollow uf WHERE uf.user.username = :username AND uf.entity = :followed")
    UserFollow findByUserAndEntity(@Param("username") String username, @Param("followed") User followed);


    /**
     * Retrieves all users followed by a specific user.
     *
     * @param username The username of the user whose followed users are to be retrieved
     * @return A list of users followed by the given user
     */
    @Query("SELECT c.entity FROM UserFollow c WHERE c.user.username = :username")
    List<User> findAllEntityByUser(@Param("username") String username);


    /**
     * Retrieves all users who are following a specific user.
     *
     * @param username The username of the user whose followers are to be retrieved
     * @return A list of users following the given user
     */
    @Query("SELECT c.user FROM UserFollow c WHERE c.entity.username = :username")
    List<User> findAllUsersByEntity(@Param("username") String username);

    /**
     * Deletes a UserFollow entry by its composite key.
     *
     * @param id The composite key of the UserFollow entry to be deleted
     */
    void deleteById(CompositeKeyUser id);

    /**
     * Retrieves all UserFollow entries for a specific user, with additional fetch of user and followed user entities.
     *
     * @param username The username of the user whose followings are to be retrieved
     * @return A list of UserFollow objects for the given user, with their associated followed users
     */
    @Query("SELECT uf FROM UserFollow uf LEFT JOIN FETCH uf.user LEFT JOIN FETCH uf.entity WHERE uf.user.username = :username")
    List<UserFollow> findAllFollowingUsers(@Param("username") String username);

    /**
     * Retrieves all UserFollow entries for a specific user, showing all users who follow the given user.
     *
     * @param username The username of the user whose followers are to be retrieved
     * @return A list of UserFollow objects showing the followers of the given user
     */
    @Query("SELECT uf FROM UserFollow uf LEFT JOIN FETCH uf.user LEFT JOIN FETCH uf.entity WHERE uf.entity.username = :username")
    List<UserFollow> findAllFollowers(@Param("username") String username);









}