package fr.uge.booqin.service.follow;

import fr.uge.booqin.hibernate.entity.CompositeKeyUser;
import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.hibernate.entity.follow.UserFollow;
import fr.uge.booqin.hibernate.entity.notification.Notification;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.repository.collection.CollectionRepository;
import fr.uge.booqin.repository.follow.UserFollowRepository;
import fr.uge.booqin.repository.user.UserRepository;
import fr.uge.booqin.service.notification.NotificationService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@AllArgsConstructor
@Service
public class UserFollowService {

    private final CollectionRepository collectionRepository;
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

        var userFollowCollection = entity.getCollections().stream()
                .filter(BookCollection::isVisible)
                .toList();

        var allBooks = userFollowCollection.stream().flatMap(x -> x.getBooks().stream()).collect(Collectors.toSet());
        var followCollection = new BookCollection(entity.getUsername() + "'s Books", false, "", allBooks);

        user.getCollections().add(followCollection);
        followCollection.setUser(user);
        userRepository.save(user);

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

    @Transactional
    public boolean subscribeOrUnsubscribeToUser(User user, Long userId) {
        var userFollowed = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("Book not found"));
        if (isFollowing(user, userFollowed)) {
            unsubscribe(user, userFollowed);
            return true;
        }
        subscribe(user, userFollowed);
        return false;
    }


    @Transactional
    public List<BookCollection> findAllFollowedUsersCollections(User user) {
        user = userRepository.findById(user.getId()).orElseThrow(() -> new RuntimeException("user not found"));
        var lstUserFollow = userFollowRepository.findAllFollowingUsers(user.getUsername());
        var lstFollowedUser = lstUserFollow.stream().map(UserFollow::getEntity).toList();

        return lstFollowedUser.stream().map(entity -> {
            var userFollow = userRepository.findUserWithCollections(entity.getId()).orElseThrow();
            var allBooks = getBooksFromUserCollections(userFollow);

            var bookCollection = new BookCollection(entity.getUsername() + "'s Books", false, "", allBooks);
            bookCollection.setUser(entity);
            return bookCollection;
        }).toList();
    }

    @Transactional
    public BookCollection findFollowedCollection(long id) {
        var userFollow = userRepository.findUserWithCollections(id).orElseThrow();
        var allBooks = getBooksFromUserCollections(userFollow);
        System.out.println("debut " +allBooks.stream().map(Book::getTitle).collect(Collectors.joining(", ")));
        var bookCollection = new BookCollection(userFollow.getUsername() + "'s Books", false, "", allBooks);
        bookCollection.setUser(userFollow);
        return bookCollection;
    }

    private Set<Book> getBooksFromUserCollections(User user) {
        return user.getCollections().stream()
                .filter(BookCollection::isVisible)
                .flatMap(collection -> collection.getBooks().stream())
                .collect(Collectors.toSet());
    }
}
