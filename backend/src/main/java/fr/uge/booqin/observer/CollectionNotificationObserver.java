package fr.uge.booqin.observer;

import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.hibernate.entity.notification.Notification;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.repository.collection.CollectionRepository;
import fr.uge.booqin.repository.user.UserRepository;
import fr.uge.booqin.service.follow.UserFollowService;
import fr.uge.booqin.service.notification.NotificationService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Service;

import java.text.MessageFormat;
import java.util.List;

/**
 * Observer for collection-related activities.
 * It listens to events such as when a book is added to a collection,
 * when a collection is updated, deleted, or created,
 * and notifies the followers of the relevant collection.
 */
@Service
@PropertySource("classpath:messages.properties")
public class CollectionNotificationObserver extends AbstractActivityObserver<BookCollection> implements CollectionObserver {

  private final UserFollowService userFollowService;
  private final CollectionRepository collectionRepository;
  private final String bookAddedMessage;
  private final String updatedMessage;
  private final String deletedMessage;
  private final String createdMessage;
  private final UserRepository userRepository;


  public CollectionNotificationObserver(NotificationService notificationService,
                                        UserFollowService userFollowService,
                                        CollectionRepository collectionRepository,
                                        @Value("${observer.collection.book.added}") String bookAddedMessage,
                                        @Value("${observer.collection.updated}") String updatedMessage,
                                        @Value("${observer.collection.deleted}") String deletedMessage,
                                        @Value("${observer.collection.created}") String createdMessage,
                                        UserRepository userRepository) {
    super(notificationService, "", "", userFollowService);
    this.userFollowService = userFollowService;
    this.collectionRepository = collectionRepository;
    this.updatedMessage = updatedMessage;
    this.bookAddedMessage = bookAddedMessage;
    this.deletedMessage = deletedMessage;
    this.createdMessage = createdMessage;
    this.userRepository = userRepository;
  }

  @Override
  protected String getResourceTitle(BookCollection collection) {
    return collection.getTitle();
  }

  @Override
  protected Long getResourceId(BookCollection collection) {
    return collection.getId();
  }

  @Override
  protected Notification.ResourceType getCommentResourceType() {
    return Notification.ResourceType.COLLECTION;
  }

  @Override
  protected Notification.ResourceType getVoteResourceType() {
    return Notification.ResourceType.COLLECTION;
  }

  @Override
  public void onBookAddedToCollection(Long collectionId, Long bookId, Long userId) {
    notifyFollowers(collectionId, userId, bookAddedMessage + "%s");
  }

  @Override
  public void onCollectionUpdated(Long collectionId, Long userId) {
    var collection = collectionRepository.findById(collectionId).orElseThrow(RuntimeException::new);
    var message = MessageFormat.format(updatedMessage, collection.getTitle());
    notifyFollowers(collectionId, userId, message);
  }

  @Override
  public void onCollectionDeleted(Long collectionId, Long userId) {
    var collection = collectionRepository.findById(collectionId).orElseThrow(RuntimeException::new);
    var message = MessageFormat.format(deletedMessage, collection.getTitle());
    notifyFollowers(collectionId, userId, message);
  }

  @Override
  public void onCollectionCreated(Long collectionId, Long userId) {
    var user  = userRepository.findById(userId).orElseThrow(RuntimeException::new);
    var message = MessageFormat.format(createdMessage, user.getUsername());
    notifyFollowers(collectionId, userId, message);
  }

  private void notifyFollowers(Long collectionId, Long userId, String messageTemplate) {
    BookCollection collection = collectionRepository.findById(collectionId)
      .orElseThrow(() -> new RuntimeException("Collection not found"));

    if (!collection.isVisible()) return;
    List<User> followers = userFollowService.findAllUsersByEntity(userId);
    followers.forEach(follower -> {
      String message = String.format(messageTemplate, collection.getTitle());
      createAndSaveNotification(follower, collection, Notification.ResourceType.COLLECTION, message);
    });
  }

  @Override
  public void onComment(User user, BookCollection collection) {
    String message = String.format("%s %s", commentMessageTemplate, user.getUsername());
    for (var follower : collection.getFollowers()) {
      createAndSaveNotification(follower.getUser(), collection, getCommentResourceType(), message);
    }
  }

  @Override
  public void onVote(User user, BookCollection collection) {
    String message = String.format("%s %s", voteMessageTemplate, user.getUsername());
    for (var follower : collection.getFollowers()) {
      createAndSaveNotification(follower.getUser(), collection, getCommentResourceType(), message);
    }
  }
}