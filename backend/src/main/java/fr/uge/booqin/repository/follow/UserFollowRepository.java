package fr.uge.booqin.repository.follow;

import fr.uge.booqin.hibernate.entity.follow.UserFollow;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import fr.uge.booqin.hibernate.entity.user.User;

import java.util.List;

@Repository
public interface UserFollowRepository extends CrudRepository<UserFollow, Long> {

    boolean existsByUserAndEntity(User follower, User followed);

    UserFollow findByUserAndEntity(User follower, User followed);

    List<UserFollow> findAllByUser(User user);

}