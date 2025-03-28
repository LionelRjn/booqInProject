package fr.uge.booqin.service.book;

import fr.uge.booqin.hibernate.entity.book.WaitingListEntry;
import fr.uge.booqin.repository.book.BookRepository;
import fr.uge.booqin.repository.book.WaitingListRepository;
import fr.uge.booqin.repository.user.UserRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceUnit;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

/// Low-level service responsible for performing direct persistence operations related to the waiting list.
/// This class assumes **no duplication checks** and should be used carefully, typically behind retry logic
/// in `WaitingListService`.
///
/// All methods are transactional and interact directly with the `EntityManager`.
///
/// @see WaitingListService
/// @see WaitingListEntry
/// @see BookRepository
/// @see WaitingListRepository
@Service
@AllArgsConstructor
public class WaitingListServiceWithFailure {
    private final UserRepository userRepository;
    private final BookRepository bookRepository;
    private final WaitingListRepository waitingListRepository;
    @PersistenceUnit
    private final EntityManagerFactory emf;
    @PersistenceContext
    private final EntityManager em;

    /// Registers a new entry in the waiting list for the given user and book.
    ///
    /// This method does **not** check for duplicates. If called on an already existing
    /// (user, book) pair, it may throw a constraint violation depending on DB setup.
    ///
    /// @param bookId the ID of the book
    /// @param userName the username of the user to register
    /// @throws NoSuchElementException if the user or book does not exist
    @Transactional
    public void registerWaitingList(long bookId, String userName) {
        var user = userRepository.findByUsername(userName).orElseThrow();
        var book = bookRepository.findById(bookId).orElseThrow();
        var waitingListEntry = new WaitingListEntry(user, book);
        em.persist(waitingListEntry);
        book.getWaitingListEntries().add(waitingListEntry);
    }

    /// Removes an entry from the waiting list for the given user and book.
    ///
    /// @param bookId the ID of the book
    /// @param userName the username of the user to unregister
    /// @throws NoSuchElementException if the waiting list entry does not exist
    @Transactional
    public void unregisterWaitingList(long bookId, String userName) {
        var waitingListEntry = waitingListRepository.findByEntityAndUser(bookId, userName).orElseThrow();
        waitingListEntry.getEntity().removeWaitingListEntry(waitingListEntry);
        em.remove(waitingListEntry);
    }

    /// Registers up to `quantity` users in the waiting list as "notified" for the given book.
    ///
    /// This simulates notifying users that the book is available, by setting their
    /// `hasBeenNotified` flag to `true`.
    ///
    /// @param bookId the ID of the book
    /// @param quantity the maximum number of users to notify
    /// @return a list of `WaitingListReservation` objects representing the users that were notified
    /// @throws NoSuchElementException if the book does not exist
    @Transactional
    public List<WaitingListService.WaitingListReservation> registerBooksToWaitingList(long bookId, int quantity) {
        var book = bookRepository.findById(bookId).orElseThrow();
        var waitingListEntries = book.getWaitingListEntries();
        if (waitingListEntries.isEmpty()) {
            return List.of();
        }
        var reservations = new ArrayList<WaitingListService.WaitingListReservation>();
        var candidates = waitingListEntries.stream().filter(entry -> !entry.isHasBeenNotified()).limit(quantity).toList();
        var maxReservations = Math.min(quantity, candidates.size());
        // If the user in the queue lends the book, should he receive it?
        for (var i = 0; i < maxReservations; i++) {
            var candidate = candidates.get(i);
            var userName = candidate.getUser().getUsername();
            candidate.setHasBeenNotified(true);
            reservations.add(new WaitingListService.WaitingListReservation(bookId, userName));
        }
        return reservations;
    }

    /// Resets the `hasBeenNotified` flag to `false` for the user, if they are registered in the waiting list.
    ///
    /// @param bookId the ID of the book
    /// @param userName the username of the user
    @Transactional
    public void resetHasBeenNotifiedIfPresent(long bookId, String userName) {
        waitingListRepository.findByEntityAndUser(bookId, userName).ifPresent(entry -> {
            entry.setHasBeenNotified(false);
        });
    }
}
