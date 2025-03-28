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

/// <summary>
/// The `UserFollowRepository` interface manages database operations for user-to-user follow relationships.
/// </summary>
@Repository
public interface UserFollowRepository extends CrudRepository<UserFollow, CompositeKeyUser> {

  /// <summary>
  /// Checks if a user is following another user.
  /// </summary>
  boolean existsByUserAndEntity(User follower, User followed);

  /// <summary>
  /// Finds a specific UserFollow relationship between two users.
  /// </summary>
  @Query("SELECT uf FROM UserFollow uf WHERE uf.user.username = :username AND uf.entity = :followed")
  UserFollow findByUserAndEntity(@Param("username") String username, @Param("followed") User followed);

  /// <summary>
  /// Retrieves all users that a specific user is following.
  /// </summary>
  @Query("SELECT c.entity FROM UserFollow c WHERE c.user.username = :username")
  List<User> findAllEntityByUser(@Param("username") String username);

  /// <summary>
  /// Retrieves all users who follow a specific user.
  /// </summary>
  @Query("SELECT c.user FROM UserFollow c WHERE c.entity.username = :username")
  List<User> findAllUsersByEntity(@Param("username") String username);

  /// <summary>
  /// Deletes a UserFollow relationship by its composite key.
  /// </summary>
  void deleteById(CompositeKeyUser id);

  /// <summary>
  /// Retrieves complete UserFollow relationships where a user is the follower.
  /// </summary>
  @Query("SELECT uf FROM UserFollow uf LEFT JOIN FETCH uf.user LEFT JOIN FETCH uf.entity WHERE uf.user.username = :username")
  List<UserFollow> findAllFollowingUsers(@Param("username") String username);

  /// <summary>
  /// Retrieves complete UserFollow relationships where a user is being followed.
  /// </summary>
  @Query("SELECT uf FROM UserFollow uf LEFT JOIN FETCH uf.user LEFT JOIN FETCH uf.entity WHERE uf.entity.username = :username")
  List<UserFollow> findAllFollowers(@Param("username") String username);
}