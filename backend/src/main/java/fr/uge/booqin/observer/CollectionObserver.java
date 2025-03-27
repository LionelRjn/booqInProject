package fr.uge.booqin.observer;

import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.hibernate.entity.user.User;

public interface CollectionObserver {
  void onBookAddedToCollection(BookCollection collection, Long bookId, Long userId);

  void onCollectionUpdated(BookCollection collection, Long userId);

  void onCollectionDeleted(BookCollection collection, Long userId);

  void onCollectionCreated(BookCollection collection, Long userId);

  void onComment(User user, BookCollection resourceId);
  void onVote(User user, BookCollection resourceId);
}