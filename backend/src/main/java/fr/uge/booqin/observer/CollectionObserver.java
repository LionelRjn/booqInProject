package fr.uge.booqin.observer;

import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.hibernate.entity.user.User;

public interface CollectionObserver {
  void onBookAddedToCollection(Long collectionId, Long bookId, Long userId);

  void onCollectionUpdated(Long collectionId, Long userId);

  void onCollectionDeleted(Long collectionId, Long userId);

  void onCollectionCreated(Long collectionId, Long userId);

  void onComment(User user, BookCollection resourceId);
  void onVote(User user, BookCollection resourceId);
}