package fr.uge.booqin.repository.follow;

import fr.uge.booqin.hibernate.entity.CompositeKeyUser;
import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.hibernate.entity.follow.CollectionFollow;
import fr.uge.booqin.hibernate.entity.follow.UserFollow;
import fr.uge.booqin.hibernate.entity.user.User;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

/**
 * Repository for managing and querying collection follow data in the database.
 * This repository provides various methods to retrieve and manipulate
 * data related to which collections a user is following.
 */
@Repository
public interface CollectionFollowRepository extends CrudRepository<CollectionFollow, CompositeKeyUser> {

    /**
     * Retrieves all CollectionFollow entries for a specific user.
     *
     * @param user The user whose followed collections are to be retrieved
     * @return A list of CollectionFollow objects for the given user
     */
    List<CollectionFollow> findAllByUser(User user);

    /**
     * Checks if a user is following a collection.
     *
     * @param follower The user following the collection
     * @param followed The collection being followed
     * @return True if the user is following the collection, otherwise false
     */
    boolean existsByUserAndEntity(User follower, BookCollection followed);


    /**
     * Retrieves all collections followed by a user, with additional fetch of related entities such as followers and users.
     *
     * @param username The username of the user whose followed collections are to be retrieved
     * @return A list of collections followed by the user, with their associated followers and user details
     */
    @Query("""
        SELECT bc FROM BookCollection bc 
        LEFT JOIN FETCH bc.followers f 
        LEFT JOIN FETCH f.user fu 
        JOIN FETCH bc.user u 
        JOIN CollectionFollow cf ON cf.entity = bc 
        JOIN cf.user cu "
        WHERE cu.username = :username
    """)
    List<BookCollection> findAllEntityByUser(@Param("username") String username);


    /**
     * Retrieves all CollectionFollow entries for a specific user, with additional fetch of user and collection entity.
     *
     * @param username The username of the user whose followed collections are to be retrieved
     * @return A list of CollectionFollow objects for the given user, with their associated collections
     */
    @Query("SELECT uf FROM CollectionFollow uf LEFT JOIN FETCH uf.user LEFT JOIN FETCH uf.entity WHERE uf.user.username = :username")
    List<CollectionFollow> findAllFollowingCollections(@Param("username") String username);

    /**
     * Retrieves a CollectionFollow entry by user and followed collection.
     *
     * @param username The username of the user
     * @param followed The collection being followed
     * @return The CollectionFollow object representing the user's follow of the given collection
     */
    @Query("SELECT uf FROM CollectionFollow uf WHERE uf.user.username = :username AND uf.entity = :followed")
    CollectionFollow findByUserAndEntity(@Param("username") String username, @Param("followed") BookCollection followed);



}
