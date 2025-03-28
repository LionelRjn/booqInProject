package fr.uge.booqin.repository.cart;

import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.book.LoanableBook;
import fr.uge.booqin.hibernate.entity.cart.Reservation;
import fr.uge.booqin.hibernate.entity.cart.ReservationStrategy;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.utils.MockBookUtils;
import fr.uge.booqin.utils.MockUserUtils;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class ReservationRepositoryTest {

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void testFindAllExpiredReservations() {
        Reservation expiredReservation = new Reservation();
        expiredReservation.setExpiresAt(LocalDateTime.now().minusDays(1)); // Expired
        entityManager.persist(expiredReservation);

        Reservation activeReservation = new Reservation();
        activeReservation.setExpiresAt(LocalDateTime.now().plusDays(1)); // Not expired
        entityManager.persist(activeReservation);

        entityManager.flush();
        List<Reservation> expiredReservations = reservationRepository.findAllExpiredReservations();

        assertEquals(1, expiredReservations.size());
        assertTrue(expiredReservations.contains(expiredReservation));
        assertFalse(expiredReservations.contains(activeReservation));
    }

    @Test
    void testFindReservationByBook_NotFound() {
        Book book = entityManager.persist( MockBookUtils.fromName("Non-existent Book"));
        User user = entityManager.persist( MockUserUtils.withUsername("yann"));
        var loanBook = entityManager.persist(new LoanableBook(book, user));

        Optional<Reservation> foundReservation = reservationRepository.findReservationByBook(loanBook);

        assertTrue(foundReservation.isEmpty());
    }

    @Test
    void testFindReservationByBook_ValidReservation() {
        Book book = entityManager.persist( MockBookUtils.fromName("Java Programming"));
        User user = entityManager.persist( MockUserUtils.withUsername("yann"));
        var loanBook = entityManager.persist(new LoanableBook(book, user));
        Reservation reservation = ReservationStrategy.CART.reserve(loanBook, user);
        reservation.setExpiresAt(LocalDateTime.now().plusDays(1)); // Not expired
        entityManager.persist(reservation);

        entityManager.flush();

        Optional<Reservation> foundReservation = reservationRepository.findReservationByBook(loanBook);

        assertTrue(foundReservation.isPresent());
        assertEquals(reservation.getId(), foundReservation.get().getId());
        assertEquals(loanBook.getId(), foundReservation.get().getBook().getId());
    }

    @Test
    void testFindReservationByBook_ExpiredReservation() {

        Book book = entityManager.persist( MockBookUtils.fromName("Java Programming"));
        User user = entityManager.persist( MockUserUtils.withUsername("yann"));
        var loanBook = entityManager.persist(new LoanableBook(book, user));
        Reservation reservation = ReservationStrategy.CART.reserve(loanBook, user);
        reservation.setExpiresAt(LocalDateTime.now().minusDays(1)); // Expired
        entityManager.persist(reservation);

        entityManager.flush();

        Optional<Reservation> foundReservation = reservationRepository.findReservationByBook(loanBook);

        assertTrue(foundReservation.isEmpty());
    }
}