package fr.uge.booqin.repository.cart;

import fr.uge.booqin.hibernate.entity.book.Author;
import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.book.LoanableBook;
import fr.uge.booqin.hibernate.entity.cart.Reservation;
import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/// <summary>
/// The `ReservationRepository` interface is a Spring Data repository responsible for managing
/// database operations related to reservations.
/// </summary>
@Repository
public interface ReservationRepository extends CrudRepository<Reservation, Long> {

    /// <summary>
    /// Retrieves all reservations that have expired (where the expiration date is less than or equal to the current time).
    /// </summary>
    @Query("Select r from Reservation r left join fetch r.book lb left join fetch lb.book b left join fetch b.loanableBooks where r.expiresAt <= NOW()")
    List<Reservation> findAllExpiredReservations();

    /// <summary>
    /// Finds a reservation that is not expired for the given book.
    /// </summary>
    /// <param name="book">The `LoanableBook` object associated with the reservation. Must not be null.</param>
    /// <returns>
    /// An `Optional<Reservation>` containing the valid reservation if found, otherwise empty.
    /// </returns>
    @Query("Select r from Reservation r left join fetch r.book where r.expiresAt > NOW() AND r.book = :book")
    Optional<Reservation> findReservationByBook(LoanableBook book);
}