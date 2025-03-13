package fr.uge.booqin.service.cart;

import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.param.PaymentIntentCreateParams;
import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.cart.Reservation;
import fr.uge.booqin.repository.book.BookRepository;
import fr.uge.booqin.repository.book.LoanableBookRepository;
import fr.uge.booqin.repository.cart.ReservationRepository;
import fr.uge.booqin.rest.book.BookNotFoundException;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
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
    private final LoanableBookRepository loanableBookRepository;

    /// <summary>
    /// Creates a reservation for a book identified by its ID. This method ensures that the book is not already reserved
    /// before creating a new reservation.
    /// </summary>
    /// <param name="bookId">The ID of the book to reserve. Must not be null.</param>
    /// <exception cref="BookNotFoundException">Thrown if no book is found with the provided ID.</exception>
    /// <exception cref="IllegalArgumentException">Thrown if the book is already reserved.</exception>
    @Transactional
    public Reservation createReservationForBook(Long bookId) {
        // TODO the function was made for previous setup of entities => Needs to make it work with new setup
        var loanableBooks = loanableBookRepository.findAllByBookId(bookId);
        // Compute attributed loaner
        var loanableBook = loanableBooks.stream().findFirst();
        if (loanableBook.isEmpty()) {
            throw new IllegalArgumentException("Book not for loan at the moment");
        }
        if (reservationRepository.findReservationByBook(loanableBook.get()).isPresent()) {
            throw new IllegalArgumentException("Book already reserved");
        }
        var reservation = new Reservation(loanableBook.get());
        return reservationRepository.save(reservation);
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
}