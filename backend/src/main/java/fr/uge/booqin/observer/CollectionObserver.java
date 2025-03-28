package fr.uge.booqin.observer;

import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.hibernate.entity.user.User;


/// Interface for observing collection-related events.
///
/// Implement this interface to react to changes in book collections,
/// including modifications, user interactions, and lifecycle events.
/// Typical implementations include:
/// - Notification systems
/// - Activity feeds
/// - Recommendation engines
/// - Cache invalidation handlers
public interface CollectionObserver {

  /// Called when a book is added to a collection.
  ///
  /// @param collection The modified collection
  /// @param bookId The ID of the added book
  /// @param userId The ID of the user who performed the addition
  void onBookAddedToCollection(BookCollection collection, Long bookId, Long userId);

  /// Called when a collection is updated.
  ///
  /// @param collection The updated collection
  /// @param userId The ID of the user who performed the update
  void onCollectionUpdated(BookCollection collection, Long userId);

  /// Called when a collection is deleted.
  ///
  /// @param collection The deleted collection
  /// @param userId The ID of the user who performed the deletion
  void onCollectionDeleted(BookCollection collection, Long userId);

  /// Called when a new collection is created.
  ///
  /// @param collection The newly created collection
  /// @param userId The ID of the user who created the collection
  void onCollectionCreated(BookCollection collection, Long userId);

  /// Called when a user comments on a collection.
  ///
  /// @param user The user who created the comment
  /// @param collection The collection that was commented on
  void onComment(User user, BookCollection collection);

  /// Called when a user votes on a collection.
  ///
  /// @param user The user who cast the vote
  /// @param collection The collection that was voted on
  void onVote(User user, BookCollection collection);
}