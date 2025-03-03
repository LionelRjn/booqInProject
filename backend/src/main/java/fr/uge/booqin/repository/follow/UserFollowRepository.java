package fr.uge.booqin.repository.follow;

import fr.uge.booqin.hibernate.entity.follow.UserFollow;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import fr.uge.booqin.hibernate.entity.user.User;

import java.util.List;

@Repository
public interface UserFollowRepository extends CrudRepository<UserFollow, Long> {

    boolean existsByUserAndEntity(User follower, User followed);

    UserFollow findByUserAndEntity(User follower, User followed);

    @Query("SELECT c FROM UserFollow c LEFT JOIN FETCH c.user u WHERE u.username = :username")
    List<UserFollow> findAllByUser(@Param("username") String username);

    @Query("SELECT c.entity FROM UserFollow c WHERE c.user.username = :username")
    List<User> findAllEntityByUser(@Param("username") String username);
}