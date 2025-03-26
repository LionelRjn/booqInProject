package fr.uge.booqin.observer;

import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.user.User;

import java.util.Set;
/**
 * Interface for observers that listen to events related to a user's cart.
 * Implementations of this interface are triggered when books are rented from the cart.
 */
public interface CartObserver {
    /**
     * This method is called when books are rented by a user.
     * Implementing classes can define actions to be taken when this event occurs,
     * such as notifying book owners, updating cart details, etc.
     */
    void onBooksRented(User borrower, User owner, Book book);
}