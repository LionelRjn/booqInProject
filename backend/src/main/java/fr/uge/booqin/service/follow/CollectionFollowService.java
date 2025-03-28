package fr.uge.booqin.service.follow;

import fr.uge.booqin.hibernate.entity.CompositeKeyUser;
import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.hibernate.entity.follow.CollectionFollow;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.repository.follow.CollectionFollowRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/// <summary>
/// The `CollectionFollowService` class provides business logic for managing collection follow relationships.
/// </summary>
@AllArgsConstructor
@Service
public class CollectionFollowService {

    private CollectionFollowRepository collectionFollowRepository;

    /// <summary>
    /// Subscribes a user to a book collection.
    /// </summary>
    @Transactional
    public void subscribe(User user, BookCollection entity) {
        var collectionFollow = new CollectionFollow();
        collectionFollow.setUser(user);
        collectionFollow.setEntity(entity);
        collectionFollow.setFollowedAt(LocalDateTime.now());
        collectionFollowRepository.save(collectionFollow);
        user.setFollowingCollections(collectionFollowRepository.findAllFollowingCollections(user.getUsername()));
        user.getFollowingCollections().add(collectionFollow);
    }

    /// <summary>
    /// Unsubscribes a user from a book collection.
    /// </summary>
    @Transactional
    public void unsubscribe(User user, BookCollection followed) {
        CollectionFollow userFollow = collectionFollowRepository.findByUserAndEntity(user.getUsername(), followed);
        if (userFollow != null) {
            CompositeKeyUser id = new CompositeKeyUser(user.getId(), followed.getId());
            collectionFollowRepository.deleteById(id);
            var followingCollections = collectionFollowRepository.findAllFollowingCollections(user.getUsername());
            followingCollections.removeIf(uf -> uf.getEntity().equals(followed));
            user.setFollowingCollections(followingCollections);
        }
    }

    /// <summary>
    /// Checks if a user is following a specific book collection.
    /// </summary>
    public boolean isFollowing(User user, BookCollection followed) {
        return collectionFollowRepository.existsByUserAndEntity(user, followed);
    }

    /// <summary>
    /// Retrieves all collections that a user is following.
    /// </summary>
    public Set<BookCollection> findFollows(User user) {
        return new HashSet<>(collectionFollowRepository.findAllEntityByUser(user.getUsername()));
    }
}