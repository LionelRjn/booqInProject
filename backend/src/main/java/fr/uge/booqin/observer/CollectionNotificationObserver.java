package fr.uge.booqin.observer;

import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.hibernate.entity.notification.Notification;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.repository.collection.CollectionRepository;
import fr.uge.booqin.service.follow.UserFollowService;
import fr.uge.booqin.service.notification.NotificationService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Observer for collection-related activities.
 * It listens to events such as when a book is added to a collection,
 * when a collection is updated, deleted, or created,
 * and notifies the followers of the relevant collection.
 */
@Service
@AllArgsConstructor
public class CollectionNotificationObserver implements CollectionObserver {

    private final NotificationService notificationService;
    private final UserFollowService userFollowService;
    private final CollectionRepository bookCollection;



    /**
     * Notifies followers when a book is added to a collection.
     *
     * @param collectionId The ID of the collection to which the book is added
     * @param bookId The ID of the book being added
     * @param userId The ID of the user who added the book
     */
    @Override
    public void onBookAddedToCollection(Long collectionId, Long bookId, Long userId) {
        List<User> followers = userFollowService.findAllUsersByEntity(userId);
        var collection = bookCollection.findById(collectionId).orElseThrow(() -> new RuntimeException("Collection not found"));
        if (!collection.isVisible()) return;
        followers.forEach(follower -> {
            Notification notification = new Notification(
                follower,
                collectionId,
                Notification.ResourceType.COLLECTION,
                Notification.NotificationType.COLLECTION_ACTIVITY,
                "Un nouveau livre a été ajouté à la collection."
            );
            notificationService.saveNotification(notification);
        });
    }

    /**
     * Notifies followers when a collection is updated.
     *
     * @param collectionId The ID of the collection that was updated
     * @param userId The ID of the user who updated the collection
     */
    @Override
    public void onCollectionUpdated(Long collectionId, Long userId) {
        List<User> followers = userFollowService.findAllUsersByEntity(userId);
        followers.forEach(follower -> {
            Notification notification = new Notification(
                follower,
                collectionId,
                Notification.ResourceType.COLLECTION,
                Notification.NotificationType.COLLECTION_ACTIVITY,
                "Une collection a été modifiée."
            );
            notificationService.saveNotification(notification);
        });
    }

    /**
     * Notifies followers when a collection is deleted.
     *
     * @param collectionId The ID of the collection that was deleted
     * @param userId The ID of the user who deleted the collection
     */
    @Override
    public void onCollectionDeleted(Long collectionId, Long userId) {
        List<User> followers = userFollowService.findAllUsersByEntity(userId);
        followers.forEach(follower -> {
            Notification notification = new Notification(
                follower,
                collectionId,
                Notification.ResourceType.COLLECTION,
                Notification.NotificationType.COLLECTION_ACTIVITY,
                "Une collection a été supprimée."
            );
            notificationService.saveNotification(notification);
        });
    }

    /**
     * Notifies followers when a new collection is created.
     *
     * @param collectionId The ID of the newly created collection
     * @param userId The ID of the user who created the collection
     */
    @Override
    public void onCollectionCreated(Long collectionId, Long userId) {
        List<User> followers = userFollowService.findAllUsersByEntity(userId);
        followers.forEach(follower -> {
            Notification notification = new Notification(
                follower,
                collectionId,
                Notification.ResourceType.COLLECTION,
                Notification.NotificationType.COLLECTION_ACTIVITY,
                "Une nouvelle collection a été créée."
            );
            notificationService.saveNotification(notification);
        });
    }
}