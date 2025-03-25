package fr.uge.booqin.observer;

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
     *
     * @param username The username of the user who rented the books
     * @param bookIds A set of book IDs that have been rented
     */
    void onBooksRented(String username, Set<Long> bookIds);
}