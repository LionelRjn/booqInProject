package fr.uge.booqin.observer;

import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.hibernate.entity.notification.Notification;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.repository.collection.CollectionRepository;
import fr.uge.booqin.repository.user.UserRepository;
import fr.uge.booqin.service.follow.UserFollowService;
import fr.uge.booqin.service.notification.NotificationService;
import org.hibernate.mapping.Collection;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
  private final String commentMessage;
  private final String voteMessage;
  private final UserRepository userRepository;


  public CollectionNotificationObserver(NotificationService notificationService,
                                        UserFollowService userFollowService,
                                        CollectionRepository collectionRepository,
                                        @Value("${observer.collection.book.added}") String bookAddedMessage,
                                        @Value("${observer.collection.updated}") String updatedMessage,
                                        @Value("${observer.collection.deleted}") String deletedMessage,
                                        @Value("${observer.collection.created}") String createdMessage,
                                        @Value("${observer.user.collection.comment.notification.message}") String commentMessage,
                                        @Value("${observer.user.collection.vote.notification.message}") String voteMessage,
                                        UserRepository userRepository) {
    super(notificationService, "", "", userFollowService);
    this.userFollowService = userFollowService;
    this.collectionRepository = collectionRepository;
    this.updatedMessage = updatedMessage;
    this.bookAddedMessage = bookAddedMessage;
    this.deletedMessage = deletedMessage;
    this.createdMessage = createdMessage;
    this.userRepository = userRepository;
    this.voteMessage = voteMessage;
    this.commentMessage = commentMessage;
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
  public void onBookAddedToCollection(BookCollection collection, Long bookId, Long userId) {
    var user  = userRepository.findById(userId).orElseThrow(RuntimeException::new);
    notifyFollowers(collection, user, bookAddedMessage + "%s");
  }

  @Override
  public void onCollectionUpdated(BookCollection collection, Long userId) {
    var user  = userRepository.findById(userId).orElseThrow(RuntimeException::new);
    var message = MessageFormat.format(updatedMessage, collection.getTitle());
    notifyFollowers(collection, user, message);
  }

  @Override
  public void onCollectionDeleted(BookCollection collection, Long userId) {
    var user  = userRepository.findById(userId).orElseThrow(RuntimeException::new);
    var message = MessageFormat.format(deletedMessage, collection.getTitle());
    notifyFollowers(collection, user, message);
  }

  @Override
  public void onCollectionCreated(BookCollection collection, Long userId) {
    var user  = userRepository.findById(userId).orElseThrow(RuntimeException::new);
    var message = MessageFormat.format(createdMessage, user.getUsername());
    notifyFollowers(collection, user, message);
  }


  private void notifyFollowers(BookCollection collection, User user, String message) {
    if (!collection.isVisible()) return;
    List<User> followers = userFollowService.findAllUsersByEntity(user.getId());
    followers.forEach(follower -> {
      createAndSaveNotification(follower, collection, Notification.ResourceType.COLLECTION, message);
    });
  }

  @Override
  public void onComment(User user, BookCollection collection) {
    String message = MessageFormat.format(commentMessage, user.getUsername(), collection.getTitle());
    collection = collectionRepository.findByIdFetchFollowers(collection.getId()).orElseThrow(RuntimeException::new);
    for (var follower : collection.getFollowers()) {
      createAndSaveNotification(follower.getUser(), collection, getCommentResourceType(), message);
    }
  }

  @Override
  public void onVote(User user, BookCollection collection) {
    String message = MessageFormat.format(voteMessage, user.getUsername(), collection.getTitle());
    collection = collectionRepository.findByIdFetchFollowers(collection.getId()).orElseThrow(RuntimeException::new);
    for (var follower : collection.getFollowers()) {
      createAndSaveNotification(follower.getUser(), collection, getCommentResourceType(), message);
    }
  }
}