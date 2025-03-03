package fr.uge.booqin.service.follow;

import fr.uge.booqin.hibernate.entity.follow.UserFollow;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.repository.follow.UserFollowRepository;
import fr.uge.booqin.repository.user.UserRepository;
import fr.uge.booqin.service.user.UserService;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@AllArgsConstructor
@Service
public class UserFollowService {

    private UserFollowRepository userFollowRepository;
    private UserRepository userRepository;

    @Transactional
    public void subscribe(User user, User entity) {
        var userFollow = new UserFollow();
        userFollow.setUser(user);
        userFollow.setEntity(entity);
        userFollow.setFollowedAt(LocalDateTime.now());
        userFollowRepository.save(userFollow);
        user.getFollowingUsers().add(userFollow);

    }

    @Transactional
    public void unsubscribe(User user, User followed) {
        UserFollow userFollow = userFollowRepository.findByUserAndEntity(user, followed);
        if (userFollow != null) {
            userFollowRepository.delete(userFollow);
            user.getFollowingUsers().remove(userFollow);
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
