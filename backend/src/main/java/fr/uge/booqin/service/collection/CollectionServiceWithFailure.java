package fr.uge.booqin.service.collection;

import fr.uge.booqin.observer.CollectionNotificationObserver;
import fr.uge.booqin.repository.collection.CollectionRepository;
import fr.uge.booqin.repository.vote.BookCollectionVoteRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceUnit;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@AllArgsConstructor
@Service
public class CollectionServiceWithFailure {
    private final CollectionRepository collectionRepository;
    private final BookCollectionVoteRepository bookCollectionVoteRepository;
    private final CollectionNotificationObserver collectionObserver;
    @PersistenceUnit
    private final EntityManagerFactory emf;
    @PersistenceContext
    private final EntityManager em;

    /// Removes a collection by its ID, ensuring all related entities are properly handled.
    ///
    /// @param id The ID of the collection to remove.
    /// @return `true` if the collection was deleted, `false` otherwise.
    @Transactional
    public boolean removeCollection(long id) {
        var collectionOpt = collectionRepository.findById(id);
        if (collectionOpt.isEmpty()) {
            return false;
        }
        var collection = collectionOpt.orElseThrow();
        // remove cascade => comments, followers
        bookCollectionVoteRepository.findByEntity(collection).forEach(em::remove);

        // notif
        var user = collection.getUser();
        if (user != null){ // c'est pas une collection globale ou la collection "Liked"
            Long userId = user.getId();
            if (collection.isVisible()) {
                collectionObserver.onCollectionDeleted(collection, userId);
            }
        }
        em.remove(collection);
        return true;
    }
}
