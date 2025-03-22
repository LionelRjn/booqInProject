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

@Service
@AllArgsConstructor
public class CollectionNotificationObserver implements CollectionObserver {

    private final NotificationService notificationService;
    private final UserFollowService userFollowService;
    private final CollectionRepository bookCollection;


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