package fr.uge.booqin.observer;

import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.user.User;

/// Interface defining cart-related event observers.
///
/// Implement this interface to react to book rental events from user carts.
/// Typical use cases include:
/// - Notifying book owners about rentals
/// - Updating inventory systems
/// - Triggering post-rental workflows
public interface CartObserver {

  /// Called when books are successfully rented from a cart.
  ///
  /// @param borrower The user who rented the books
  /// @param owner The original owner of the books
  /// @param book The book that was rented
  ///
  /// Implementations should handle:
  /// - Notification creation
  /// - Rental record keeping
  /// - Any post-rental processing
  void onBooksRented(User borrower, User owner, Book book);
}