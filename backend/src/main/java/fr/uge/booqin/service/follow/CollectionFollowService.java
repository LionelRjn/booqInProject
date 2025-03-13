package fr.uge.booqin.service.follow;


import fr.uge.booqin.hibernate.entity.CompositeKeyUser;
import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.hibernate.entity.follow.BookFollow;
import fr.uge.booqin.hibernate.entity.follow.CollectionFollow;
import fr.uge.booqin.hibernate.entity.follow.UserFollow;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.model.collection.CollectionDTO;
import fr.uge.booqin.repository.follow.CollectionFollowRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.hibernate.mapping.Collection;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@AllArgsConstructor
@Service
public class CollectionFollowService {

    private CollectionFollowRepository collectionFollowRepository;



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

    @Transactional
    public void unsubscribe(User user, BookCollection followed) {
        CollectionFollow userFollow = collectionFollowRepository.findByUserAndEntity(user.getUsername(), followed);
        if (userFollow != null) {
            CompositeKeyUser id = new CompositeKeyUser(user.getId(), followed.getId()); // Clé composite
            collectionFollowRepository.deleteById(id);
            var followingCollections = collectionFollowRepository.findAllFollowingCollections(user.getUsername());
            followingCollections.removeIf(uf -> uf.getEntity().equals(followed));
            user.setFollowingCollections(followingCollections);
        }
    }

    public boolean isFollowing(User user, BookCollection followed) {
        return collectionFollowRepository.existsByUserAndEntity(user, followed);
    }

    @Transactional
    public Set<BookCollection> findFollows(User user) {
        return new HashSet<>(collectionFollowRepository.findAllEntityByUser(user.getUsername()));
    }

    @Transactional
    public List<CollectionFollow> findFollowedCollections(String username) {
        return collectionFollowRepository.findAllFollowingCollections(username);
    }

}
