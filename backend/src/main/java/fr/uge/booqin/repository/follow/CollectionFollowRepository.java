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

/// <summary>
/// The `CollectionFollowRepository` interface manages database operations for collection follow relationships.
/// </summary>
@Repository
public interface CollectionFollowRepository extends CrudRepository<CollectionFollow, CompositeKeyUser> {

  /// <summary>
  /// Checks if a user is following a specific collection.
  /// </summary>
  boolean existsByUserAndEntity(User follower, BookCollection followed);

  /// <summary>
  /// Retrieves all collections followed by a user with complete relationship details.
  /// </summary>
  @Query("""
        SELECT bc FROM BookCollection bc 
        LEFT JOIN FETCH bc.followers f 
        LEFT JOIN FETCH f.user fu 
        LEFT JOIN FETCH bc.user u 
        JOIN CollectionFollow cf ON cf.entity = bc 
        JOIN cf.user cu 
        WHERE cu.username = :username
    """)
  List<BookCollection> findAllEntityByUser(@Param("username") String username);

  /// <summary>
  /// Retrieves complete CollectionFollow relationships for a user.
  /// </summary>
  @Query("SELECT uf FROM CollectionFollow uf LEFT JOIN FETCH uf.user LEFT JOIN FETCH uf.entity WHERE uf.user.username = :username")
  List<CollectionFollow> findAllFollowingCollections(@Param("username") String username);

  /// <summary>
  /// Finds a specific CollectionFollow relationship between a user and a collection.
  /// </summary>
  @Query("SELECT uf FROM CollectionFollow uf WHERE uf.user.username = :username AND uf.entity = :followed")
  CollectionFollow findByUserAndEntity(@Param("username") String username, @Param("followed") BookCollection followed);
}