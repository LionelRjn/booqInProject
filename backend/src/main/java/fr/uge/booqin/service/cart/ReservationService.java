package fr.uge.booqin.service.cart;

import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.param.PaymentIntentCreateParams;
import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.cart.Reservation;
import fr.uge.booqin.repository.book.BookRepository;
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
    private final BookRepository bookRepository;

    /// <summary>
    /// Creates a reservation for a book identified by its ID.
    /// </summary>
    /// <param name="bookId">The ID of the book to reserve. Must not be null.</param>
    /// <returns>
    /// The created `Reservation` object.
    /// </returns>
    /// <exception cref="BookNotFoundException">Thrown if no book is found with the provided ID.</exception>
    public Reservation createReservationForBook(Long bookId) {
        var book = bookRepository.findById(bookId).orElseThrow(() -> new BookNotFoundException(bookId));
        var reservation = new Reservation(book);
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