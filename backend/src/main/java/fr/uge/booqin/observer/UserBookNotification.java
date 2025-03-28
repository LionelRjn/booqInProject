package fr.uge.booqin.observer;

import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.user.User;

/// Interface for observing user-book interaction events.
///
/// Implement this interface to react to user activities related to books,
/// particularly commenting and voting. Typical implementations include:
/// - Notification systems
/// - Activity tracking
/// - Recommendation systems
/// - Social feed updates
///
/// Note: Observers should handle these events asynchronously when possible
/// to avoid impacting user experience.
public interface UserBookNotification {

  /// Called when a user comments on a book.
  ///
  /// @param user The user who created the comment (non-null)
  /// @param book The book that was commented on (non-null)
  ///
  /// Implementation should:
  /// - Verify both parameters are non-null
  /// - Handle the event within reasonable time
  /// - Consider idempotency for duplicate events
  void onComment(User user, Book book);

  /// Called when a user votes on a book.
  ///
  /// @param user The user who cast the vote (non-null)
  /// @param book The book that was voted on (non-null)
  ///
  /// Implementation should:
  /// - Verify vote validity
  /// - Handle both upvotes and downvotes
  /// - Consider rate limiting
  void onVote(User user, Book book);
}
