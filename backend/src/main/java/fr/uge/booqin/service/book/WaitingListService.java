package fr.uge.booqin.service.book;

import fr.uge.booqin.repository.book.WaitingListRepository;
import lombok.AllArgsConstructor;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;

import java.util.List;

/// Service for managing a user's subscription to the waiting list of a book.
@Service
@AllArgsConstructor
public class WaitingListService {
    private final WaitingListRepository waitingListRepository;
    private final WaitingListServiceWithFailure waitingListServiceWithFailure;

    /// Toggles the user's registration status for a book's waiting list.
    /// If the user is already registered, they are unregistered. Otherwise, they are registered.
    ///
    /// @param bookId the ID of the book
    /// @param username the name of the user
    /// @return `true` if the user was registered as a result of the toggle, `false` if they were unregistered
    public boolean toggleWaitingList(long bookId, String username) {
        if (isUserRegistered(bookId, username)) {
            unregisterWaitingList(bookId, username);
            return false;
        } else {
            registerWaitingList(bookId, username);
            return true;
        }
    }

    /// Registers the user to the waiting list for a specific book, retrying on optimistic locking failures.
    /// If the user is already registered, this method does nothing.
    ///
    /// @param bookId the ID of the book
    /// @param userName the name of the user to register
    public void registerWaitingList(long bookId, String userName) {
        while (true) {
            if (waitingListRepository.findByEntityAndUser(bookId, userName).isPresent()) {
                return;
            }
            try {
                waitingListServiceWithFailure.registerWaitingList(bookId, userName);
                return;
            } catch (OptimisticLockingFailureException e) {
                continue;
            }
        }
    }

    /// Unregisters the user from the waiting list for a specific book, retrying on optimistic locking failures.
    /// If the user is not registered, this method does nothing.
    ///
    /// @param bookId the ID of the book
    /// @param userName the name of the user to unregister
    public void unregisterWaitingList(long bookId, String userName) {
        while (true) {
            if (waitingListRepository.findByEntityAndUser(bookId, userName).isEmpty()) {
                return;
            }
            try {
                waitingListServiceWithFailure.unregisterWaitingList(bookId, userName);
                return;
            } catch (OptimisticLockingFailureException e) {
                continue;
            }
        }
    }

    /// Checks whether a user is registered in the waiting list for a specific book.
    ///
    /// @param bookId the ID of the book
    /// @param userName the name of the user
    /// @return `true` if the user is registered, `false` otherwise
    public boolean isUserRegistered(long bookId, String userName) {
        return waitingListRepository.findByEntityAndUser(bookId, userName).isPresent();
    }

    /// Represents a simple waiting list reservation entry.
    ///
    /// @param bookId the ID of the book
    /// @param userName the name of the user
    public record WaitingListReservation(long bookId, String userName) {

    }

    /// Registers multiple users to a book’s waiting list, retrying on optimistic locking failure.
    ///
    /// @param bookId the ID of the book
    /// @param quantity the number of users to register
    /// @return a list of reservation entries representing the newly registered users
    public List<WaitingListReservation> registerBooksToWaitingList(long bookId, int quantity) {
        while (true) {
            try {
                return waitingListServiceWithFailure.registerBooksToWaitingList(bookId, quantity);
            } catch (OptimisticLockingFailureException e) {
                continue;
            }
        }
    }

    /// Resets the "hasBeenNotified" flag for a user on a book's waiting list entry, if it exists.
    ///
    /// @param bookId the ID of the book
    /// @param userName the name of the user whose notification status should be reset
    public void resetHasBeenNotifiedIfPresent(long bookId, String userName) {
        while (true) {
            try {
                waitingListServiceWithFailure.resetHasBeenNotifiedIfPresent(bookId, userName);
                return;
            } catch (OptimisticLockingFailureException e) {
                continue;
            }
        }
    }
}
