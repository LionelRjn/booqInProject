package fr.uge.booqin.service.cart;

import fr.uge.booqin.hibernate.entity.book.LoanableBook;
import fr.uge.booqin.hibernate.entity.cart.Reservation;
import fr.uge.booqin.repository.book.LoanRepository;
import fr.uge.booqin.repository.book.LoanableBookRepository;
import fr.uge.booqin.repository.cart.ReservationRepository;
import lombok.AllArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/// <summary>
/// The `ReservationService` class is a service layer component responsible for managing
/// operations related to book reservations.
/// </summary>
@Service
@AllArgsConstructor()
public class ReservationService {
    private final ReservationRepository reservationRepository;
    private final LoanableBookRepository loanableBookRepository;
    private final LoanRepository loanRepository;

    /// <summary>
    /// Creates a reservation for a book identified by its ID. This method ensures that the book is not already reserved
    /// and selects the most suitable loanable book based on the owner's borrowing history.
    /// </summary>
    /// <exception cref="IllegalArgumentException">Thrown if no loanable books are available for the specified book.</exception>
    @Transactional
    public Reservation createReservationForBook(Long bookId) {
        var loanableBooks = loanableBookRepository.findAllAvailableLoanableBook(bookId).stream()
                .filter(l -> {
                    var res = reservationRepository.findReservationByBook(l);
                    return res.isEmpty() ||
                        res.get().getExpiresAt().isBefore(LocalDateTime.now()); // If so reservation collection will take place in few time and delete it so counts it as empty !
                }).toList();
        var chosenLoanableBook = computeLoanableBookSelection(loanableBooks);
        var reservation = new Reservation(chosenLoanableBook);
        return reservationRepository.save(reservation);
    }

    /// <summary>
    /// Computes the most suitable loanable book from a list of available loanable books.
    /// The selection is based on the owner's borrowing history, prioritizing owners with a higher count of borrowed books.
    /// </summary>
    /// <exception cref="IllegalArgumentException">Thrown if the list of loanable books is empty.</exception>
    private LoanableBook computeLoanableBookSelection(List<LoanableBook> loanableBooks) {
        if (loanableBooks.isEmpty()) {
            throw new IllegalArgumentException("Book not for loan at the moment");
        }
        var chosenLoanableBook = loanableBooks.get(0); // Valid since checked set size prior to this
        var chosenOwnerBookBorrowedCount = loanRepository.findAllByBorrowerIdFetchBookAndOwner(chosenLoanableBook.getOwner().getId()).size();
        for (var loanableBook : loanableBooks) {
            var ownerBookBorrowedCount = loanRepository.findAllByBorrowerIdFetchBookAndOwner(loanableBook.getOwner().getId()).size();
            if (ownerBookBorrowedCount > chosenOwnerBookBorrowedCount) {
                chosenOwnerBookBorrowedCount = ownerBookBorrowedCount;
                chosenLoanableBook = loanableBook;
            }
        }
        return chosenLoanableBook;
    }

    /// <summary>
    /// Cleans up expired reservations by deleting them from the database.
    /// This method is scheduled to run every minute.
    /// </summary>
    @Scheduled(fixedRate = 60_000)
    @Transactional
    public void cleanupExpiredReservations() {
        var expiredReservations = reservationRepository.findAllExpiredReservations();
        reservationRepository.deleteAll(expiredReservations);
    }

    /// <summary>
    /// Deletes the reservation associated with a specific loanable book, if such a reservation exists.
    /// </summary>
    public void deleteReservationForLoanableBook(LoanableBook loanableBook) {
        reservationRepository.findReservationByBook(loanableBook).ifPresent(reservationRepository::delete);
    }
}