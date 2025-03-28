package fr.uge.booqin.service.cart;

import fr.uge.booqin.hibernate.entity.book.LoanableBook;
import fr.uge.booqin.hibernate.entity.cart.Reservation;
import fr.uge.booqin.hibernate.entity.cart.ReservationStrategy;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.repository.cart.ReservationRepository;
import fr.uge.booqin.service.book.LoanableBookService;
import fr.uge.booqin.service.book.WaitingListService;
import lombok.AllArgsConstructor;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/// <summary>
/// The `ReservationService` class is a service layer component responsible for managing
/// operations related to book reservations.
/// </summary>
@Service
@AllArgsConstructor()
public class ReservationService {
    private final ReservationRepository reservationRepository;
    private final LoanableBookService loanableBookService;
    private final WaitingListService waitingListService;

    /// <summary>
    /// Creates a reservation for a book identified by its ID with the provided strategy.
    /// This method ensures that the book is not already reserved and selects the most suitable
    /// loanable book based on the owner's borrowing history.
    /// </summary>
    /// <exception cref="IllegalArgumentException">Thrown if no loanable books are available for the specified book.</exception>
    @Retryable(retryFor = ObjectOptimisticLockingFailureException.class)
    @Transactional
    public Reservation createReservationForBook(Long bookId, User user, ReservationStrategy strategy) {
        var chosenLoanableBook = loanableBookService.findBestLoanableBookCandidate(user, bookId).orElseThrow(() -> new IllegalArgumentException("Book not for loan at the moment"));
        var reservation = strategy.reserve(chosenLoanableBook, user);
        return reservationRepository.save(reservation);
    }

    /// <summary>
    /// Cleans up expired reservations by deleting them from the database.
    /// This method is scheduled to run every minute.
    /// </summary>
    @Retryable(retryFor = ObjectOptimisticLockingFailureException.class)
    @Scheduled(fixedRate = 60_000)
    @Transactional
    public void cleanupExpiredReservations() {
        var expiredReservations = reservationRepository.findAllExpiredReservations();
        expiredReservations.forEach(reservation -> {
            var bookId = reservation.getBook().getBook().getId();
            var userName = reservation.getUser().getUsername();
            waitingListService.resetHasBeenNotifiedIfPresent(bookId, userName);
        });
        reservationRepository.deleteAll(expiredReservations);
    }

    /// <summary>
    /// Deletes the reservation associated with a specific loanable book, if such a reservation exists.
    /// The loanable book becomes available for loan again after the reservation is deleted.
    /// </summary>
    /// <exception cref="BookNotFoundException">Thrown if no book is found with the provided ID.</exception>
    @Retryable(retryFor = ObjectOptimisticLockingFailureException.class)
    @Transactional
    public void deleteReservationForLoanableBook(LoanableBook loanableBook) {
        reservationRepository.findReservationByBook(loanableBook).ifPresent(reservationRepository::delete);
    }

    /// <summary>
    /// Checks if a loanable book is available for a specific user. A loanable book is considered available if:
    /// - It is not currently reserved, or
    /// - It is reserved by the same user.
    /// </summary>
    public boolean isLoanableBookAvailableForUser(LoanableBook loanableBook, User user) {
        var reservation = reservationRepository.findReservationByBook(loanableBook);
        return reservation.isEmpty() || reservation.get().getUser().equals(user);
    }
}