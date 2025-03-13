package fr.uge.booqin.service.cart;

import fr.uge.booqin.hibernate.entity.book.LoanableBook;
import fr.uge.booqin.hibernate.entity.cart.Reservation;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.repository.book.BookRepository;
import fr.uge.booqin.repository.book.LoanRepository;
import fr.uge.booqin.repository.book.LoanableBookRepository;
import fr.uge.booqin.repository.cart.ReservationRepository;
import fr.uge.booqin.rest.book.BookNotFoundException;
import fr.uge.booqin.service.book.BookService;
import fr.uge.booqin.service.book.LoanableBookService;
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
    private final LoanableBookService loanableBookService;

    /// <summary>
    /// Creates a reservation for a book identified by its ID. This method ensures that the book is not already reserved
    /// and selects the most suitable loanable book based on the owner's borrowing history.
    /// </summary>
    /// <returns>
    /// The created `Reservation` object.
    /// </returns>
    /// <exception cref="IllegalArgumentException">Thrown if no loanable books are available for the specified book.</exception>
    /// <exception cref="BookNotFoundException">Thrown if no book is found with the provided ID.</exception>
    @Transactional
    public Reservation createReservationForBook(Long bookId, User user) {
        var loanableBooks = loanableBookService.retrieveAllAvailableLoanableBooks(bookId);
        var chosenLoanableBook = computeLoanableBookSelection(loanableBooks);
        var reservation = new Reservation(chosenLoanableBook, user);
        return reservationRepository.save(reservation);
    }

    /// <summary>
    /// Computes the most suitable loanable book from a list of available loanable books.
    /// The selection is based on the owner's borrowing history, prioritizing owners with a higher count of borrowed books.
    /// </summary>
    /// <returns>
    /// The selected `LoanableBook` object.
    /// </returns>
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
    /// The loanable book becomes available for loan again after the reservation is deleted.
    /// </summary>
    /// <exception cref="BookNotFoundException">Thrown if no book is found with the provided ID.</exception>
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