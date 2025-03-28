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
import fr.uge.booqin.rest.book.BookNotFoundException;
import fr.uge.booqin.service.notification.NotificationService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/// <summary>
/// The `UserFollowService` class provides business logic for managing user-to-user follow relationships.
/// It handles operations related to users following or unfollowing other users and their collections.
/// </summary>
/// <remarks>
/// Key responsibilities:
/// - Managing user follow/unfollow operations
/// - Tracking follow timestamps
/// - Maintaining bidirectional relationship consistency
/// - Providing access to followed users' collections
/// - Handling notification generation
/// </remarks>
@AllArgsConstructor
@Service
public class UserFollowService {

    @PersistenceContext
    private EntityManager entityManager;
    private final UserFollowRepository userFollowRepository;
    private final UserRepository userRepository;

    /// <summary>
    /// Subscribes a user to follow another user.
    /// </summary>
    @Transactional
    public void subscribe(User user, User entity) {
        var userFollow = new UserFollow();
        userFollow.setUser(user);
        userFollow.setEntity(entity);
        userFollow.setFollowedAt(LocalDateTime.now());

        if (!entityManager.contains(userFollow)) {
            userFollow = entityManager.merge(userFollow);
        }
        userFollowRepository.save(userFollow);

        user.setFollowingUsers(userFollowRepository.findAllFollowingUsers(user.getUsername()));
        if (!user.getFollowingUsers().contains(userFollow)) {
            user.getFollowingUsers().add(userFollow);
        }

        entity = userRepository.findUserWithCollections(entity.getId()).orElseThrow();
        user = userRepository.findUserWithCollections(user.getId()).orElseThrow();

        userRepository.save(user);

        entity.setFollowers(userFollowRepository.findAllFollowers(entity.getUsername()));
        if (!entity.getFollowers().contains(userFollow)) {
            entity.getFollowers().add(userFollow);
        }
    }

    /// <summary>
    /// Unsubscribes a user from following another user.
    /// </summary>
    @Transactional
    public void unsubscribe(User user, User followed) {
        UserFollow userFollow = userFollowRepository.findByUserAndEntity(user.getUsername(), followed);
        if (userFollow != null) {
            CompositeKeyUser id = new CompositeKeyUser(user.getId(), followed.getId());
            userFollowRepository.deleteById(id);
            var followingUsers = userFollowRepository.findAllFollowingUsers(user.getUsername());
            followingUsers.removeIf(uf -> uf.getEntity().equals(followed));
            user.setFollowingUsers(followingUsers);

            var followers = userFollowRepository.findAllFollowers(followed.getUsername());
            followers.removeIf(uf -> uf.getEntity().equals(followed));
            followed.setFollowers(followers);
        }
    }

    /// <summary>
    /// Checks if a user is following another user.
    /// </summary>
    public boolean isFollowing(User user, User followed) {
        return userFollowRepository.existsByUserAndEntity(user, followed);
    }

    /// <summary>
    /// Retrieves all users that a specific user is following.
    /// </summary>
    public Set<User> findFollows(User user) {
        return new HashSet<>(userFollowRepository.findAllEntityByUser(user.getUsername()));
    }

    /// <summary>
    /// Retrieves all users who follow a specific user.
    /// </summary>
    /// <exception cref="UsernameNotFoundException">Thrown if the specified user cannot be found.</exception>
    @Transactional
    public List<User> findAllUsersByEntity(Long userId) {
        var user = userRepository.findById(userId).orElseThrow(() -> new UsernameNotFoundException("user not found"));
        return userFollowRepository.findAllUsersByEntity(user.getUsername());
    }

    /// <summary>
    /// Toggles a user's follow status for another user (follows if not following, unfollows if already following).
    /// </summary>
    /// <exception cref="UsernameNotFoundException">Thrown if the specified user cannot be found.</exception>
    @Transactional
    public boolean subscribeOrUnsubscribeToUser(User user, Long userId) {
        var userFollowed = userRepository.findById(userId).orElseThrow(() -> new UsernameNotFoundException("user not found"));
        if (isFollowing(user, userFollowed)) {
            unsubscribe(user, userFollowed);
            return true;
        }
        subscribe(user, userFollowed);
        return false;
    }

    /// <summary>
    /// Retrieves all visible collections from users that the specified user follows.
    /// </summary>
    /// <exception cref="UsernameNotFoundException">Thrown if the specified user cannot be found.</exception>
    @Transactional
    public List<BookCollection> findAllFollowedUsersCollections(User user) {
        user = userRepository.findById(user.getId()).orElseThrow(() -> new UsernameNotFoundException("user not found"));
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

    /// <summary>
    /// Retrieves a combined collection of all books from a specific user's visible collections.
    /// </summary>
    @Transactional
    public BookCollection findFollowedCollection(long id) {
        var userFollow = userRepository.findUserWithCollections(id).orElseThrow();
        var allBooks = getBooksFromUserCollections(userFollow);
        var bookCollection = new BookCollection(userFollow.getUsername() + "'s Books", false, "", allBooks);
        bookCollection.setUser(userFollow);
        return bookCollection;
    }

    /// <summary>
    /// Helper method to extract all books from a user's visible collections.
    /// </summary>
    private Set<Book> getBooksFromUserCollections(User user) {
        return user.getCollections().stream()
                .filter(BookCollection::isVisible)
                .flatMap(collection -> collection.getBooks().stream())
                .collect(Collectors.toSet());
    }
}