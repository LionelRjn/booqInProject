package fr.uge.booqin.observer;

import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.user.User;

public interface UserBookNotification {
  void onComment(User user, Book book);
  void onVote(User user, Book book);
}
