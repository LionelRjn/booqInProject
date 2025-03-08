package fr.uge.booqin.service.cart;

import com.stripe.util.StreamUtils;
import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.cart.Reservation;
import fr.uge.booqin.repository.book.BookRepository;
import fr.uge.booqin.repository.cart.ReservationRepository;
import fr.uge.booqin.rest.book.BookNotFoundException;
import fr.uge.booqin.service.book.AuthorService;
import fr.uge.booqin.service.book.BookService;
import fr.uge.booqin.service.book.CategoryService;
import fr.uge.booqin.utils.MockBookUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.annotation.Rollback;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Import({ReservationService.class})
class ReservationServiceIntegrationTest {

    @Autowired
    private ReservationService reservationService;

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private TestEntityManager em;

    @Test
    void testCreateReservationForBook_Success() {
        Book book = em.persist(MockBookUtils.fromName("Book 1"));

        Reservation reservation = reservationService.createReservationForBook(book.getId());

        assertNotNull(reservation);
        assertEquals(book.getId(), reservation.getBook().getId());
        assertTrue(reservationRepository.findById(reservation.getId()).isPresent());
    }

    @Test
    void testCreateReservationForBook_BookAlreadyReserved() {
        Book book = em.persist(MockBookUtils.fromName("Book 1"));

        Reservation existingReservation = new Reservation(book);
        reservationRepository.save(existingReservation);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> reservationService.createReservationForBook(book.getId())
        );
        assertEquals("Book already reserved", exception.getMessage());
    }

    @Test
    void testCreateReservationForBook_BookNotFound() {
        BookNotFoundException exception = assertThrows(
                BookNotFoundException.class,
                () -> reservationService.createReservationForBook(0L)
        );
        assertEquals("Could not find book with id " + 0L , exception.getMessage());
    }

    @Test
    void testCleanupExpiredReservations() {
        Book book = em.persist(MockBookUtils.fromName("Book 1"));
        Book book2 = em.persist(MockBookUtils.fromName("Book 2"));

        Reservation expiredReservation = new Reservation(book);
        expiredReservation.setExpiresAt(LocalDateTime.now().minusDays(1)); // Expired
        expiredReservation= em.persist(expiredReservation);

        Reservation activeReservation = new Reservation(book2);
        activeReservation.setExpiresAt(LocalDateTime.now().plusDays(1)); // Not expired
        activeReservation= em.persist(activeReservation);

        reservationService.cleanupExpiredReservations();

        List<Reservation> remainingReservations = StreamSupport.stream(reservationRepository.findAll().spliterator(), false).toList();
        assertEquals(1, remainingReservations.size());
        assertEquals(activeReservation.getId(), remainingReservations.get(0).getId());
    }
}