package fr.uge.booqin.observer;

import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.user.User;

/// Observer interface for book-related activities.
///
/// Implement this interface to react to:
/// - New comments on books
/// - New votes on books
///
/// Typical implementations include:
/// - Notification systems
/// - Activity feeds
/// - Recommendation engines
public interface BookObserver {

  /// Called when a new comment is added to a book.
  ///
  /// @param user The user who created the comment
  /// @param book The book that was commented on
  void onComment(User user, Book book);

  /// Called when a new vote is cast on a book.
  ///
  /// @param user The user who cast the vote
  /// @param book The book that was voted on
  void onVote(User user, Book book);
}
