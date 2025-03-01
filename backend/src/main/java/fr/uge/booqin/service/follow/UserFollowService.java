package fr.uge.booqin.service.follow;

import fr.uge.booqin.hibernate.entity.follow.UserFollow;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.repository.follow.UserFollowRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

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
    }

    @Transactional
    public void unsubscribe(User user, User followed) {
        UserFollow userFollow = userFollowRepository.findByUserAndEntity(user, followed);
        if (userFollow != null) {
            userFollowRepository.delete(userFollow);
        }
    }

    public boolean isFollowing(User user, User followed) {
        return userFollowRepository.existsByUserAndEntity(user, followed);
    }
}
