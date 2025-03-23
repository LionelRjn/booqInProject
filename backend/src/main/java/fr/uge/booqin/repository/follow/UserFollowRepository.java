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

@Repository
public interface UserFollowRepository extends CrudRepository<UserFollow, CompositeKeyUser> {

    boolean existsByUserAndEntity(User follower, User followed);

    @Query("SELECT uf FROM UserFollow uf WHERE uf.user.username = :username AND uf.entity = :followed")
    UserFollow findByUserAndEntity(@Param("username") String username, @Param("followed") User followed);


    @Query("SELECT c.entity FROM UserFollow c WHERE c.user.username = :username")
    List<User> findAllEntityByUser(@Param("username") String username);

    @Query("SELECT c.user FROM UserFollow c WHERE c.entity.username = :username")
    List<User> findAllUsersByEntity(@Param("username") String username);

    void deleteById(CompositeKeyUser id);

    /**
     *
     * @param username
     * @return The users that username user is following
     */
    @Query("SELECT uf FROM UserFollow uf LEFT JOIN FETCH uf.user LEFT JOIN FETCH uf.entity WHERE uf.user.username = :username")
    List<UserFollow> findAllFollowingUsers(@Param("username") String username);

    @Query("SELECT uf FROM UserFollow uf LEFT JOIN FETCH uf.user LEFT JOIN FETCH uf.entity WHERE uf.entity.username = :username")
    List<UserFollow> findAllFollowers(@Param("username") String username);









}