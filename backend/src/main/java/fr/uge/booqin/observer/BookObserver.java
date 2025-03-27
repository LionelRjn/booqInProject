package fr.uge.booqin.observer;

import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.user.User;

public interface BookObserver {
  void onComment(User user, Book resourceId);
  void onVote(User user, Book resourceId);
}
