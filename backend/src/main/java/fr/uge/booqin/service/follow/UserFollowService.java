package fr.uge.booqin.service.follow;

import fr.uge.booqin.hibernate.entity.CompositeKeyUser;
import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.hibernate.entity.follow.UserFollow;
import fr.uge.booqin.hibernate.entity.notification.Notification;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.repository.follow.UserFollowRepository;
import fr.uge.booqin.repository.user.UserRepository;
import fr.uge.booqin.service.notification.NotificationService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@AllArgsConstructor
@Service
public class UserFollowService {

    @PersistenceContext
    private EntityManager entityManager;
    private final UserFollowRepository userFollowRepository;
    private final NotificationService notificationService;
    private final UserRepository userRepository;

    @Transactional
    public void subscribe(User user, User entity) {
        var userFollow = new UserFollow();
        userFollow.setUser(user);
        userFollow.setEntity(entity);
        userFollow.setFollowedAt(LocalDateTime.now());

        // Vérification avant de sauvegarder
        if (!entityManager.contains(userFollow)) {
            userFollow = entityManager.merge(userFollow);
        }
        userFollowRepository.save(userFollow);

        // Mettre à jour la liste des utilisateurs suivis par 'user'
        user.setFollowingUsers(userFollowRepository.findAllFollowingUsers(user.getUsername()));
        if (!user.getFollowingUsers().contains(userFollow)) {
            user.getFollowingUsers().add(userFollow);
        }

        // Récupération de l'entité avec ses collections
        entity = userRepository.findUserWithCollections(entity.getId()).orElseThrow();
        user = userRepository.findUserWithCollections(user.getId()).orElseThrow();
        var newCollection = new HashSet<>(user.getCollections());

        var userFollowCollection = entity.getCollections().stream()
                .filter(BookCollection::isVisible)
                .toList();

        // Rendre les collections invisibles et les ajouter
        userFollowCollection.forEach(x -> x.setVisible(false));
        newCollection.addAll(userFollowCollection);
        user.setCollections(newCollection.stream().toList());

        // Mettre à jour la liste des followers de 'entity'
        entity.setFollowers(userFollowRepository.findAllFollowers(entity.getUsername()));
        if (!entity.getFollowers().contains(userFollow)) {
            entity.getFollowers().add(userFollow);
        }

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

    @Transactional
    public Set<User> findFollowers(User user) {
        return new HashSet<>(userFollowRepository.findAllUsersByEntity(user.getUsername()));
    }

    public List<User> findAllUsersByEntity(Long userId) {
        var user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("user not found"));
        return userFollowRepository.findAllUsersByEntity(user.getUsername());
    }
}
