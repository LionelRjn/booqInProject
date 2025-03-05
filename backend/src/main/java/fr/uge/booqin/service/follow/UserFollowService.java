package fr.uge.booqin.service.follow;

import fr.uge.booqin.hibernate.entity.CompositeKeyUser;
import fr.uge.booqin.hibernate.entity.follow.UserFollow;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.repository.follow.UserFollowRepository;
import fr.uge.booqin.repository.user.UserRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceUnit;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@AllArgsConstructor
@Service
public class UserFollowService {

    private UserFollowRepository userFollowRepository;


    @Transactional
    public void subscribe(User user, User entity) {
        var userFollow = new UserFollow();
        userFollow.setUser(user);
        userFollow.setEntity(entity);
        userFollow.setFollowedAt(LocalDateTime.now());
        userFollowRepository.save(userFollow);
        user.setFollowingUsers(userFollowRepository.findAllFollowingUsers(user.getUsername()));
        user.getFollowingUsers().add(userFollow);


        entity.setFollowers(userFollowRepository.findAllFollowers(entity.getUsername()));
        entity.getFollowers().add(userFollow);
        System.out.println("sssiiiiiizzzeeee " + entity.getFollowers().size());

    }

    @Transactional
    public void unsubscribe(User user, User followed) {
        UserFollow userFollow = userFollowRepository.findByUserAndEntity(user.getUsername(), followed);
        if (userFollow != null) {
            CompositeKeyUser id = new CompositeKeyUser(user.getId(), followed.getId()); // Clé composite
            userFollowRepository.deleteById(id);
            var followingUsers = userFollowRepository.findAllFollowingUsers(user.getUsername());
            followingUsers.removeIf(uf -> uf.getEntity().equals(followed));
            user.setFollowingUsers(followingUsers);

            var followers = userFollowRepository.findAllFollowers(followed.getUsername());
            followers.removeIf(uf -> uf.getEntity().equals(followed));
            followed.setFollowers(followers);
            System.out.println("sssiiiiiizzzeeee " + followers.size());
        }
    }

    public boolean isFollowing(User user, User followed) {
        return userFollowRepository.existsByUserAndEntity(user, followed);
    }

    @Transactional
    public Set<User> findFollows(User user) {
        return new HashSet<>(userFollowRepository.findAllEntityByUser(user.getUsername()));
    }

}
