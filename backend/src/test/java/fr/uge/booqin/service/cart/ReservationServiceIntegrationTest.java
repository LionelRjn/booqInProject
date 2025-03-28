package fr.uge.booqin.service.cart;

import fr.uge.booqin.hibernate.entity.book.*;
import fr.uge.booqin.hibernate.entity.cart.Reservation;
import fr.uge.booqin.hibernate.entity.cart.ReservationStrategy;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.repository.cart.ReservationRepository;
import fr.uge.booqin.service.book.LoanableBookService;
import fr.uge.booqin.service.book.LoanableBookServiceWithFailure;
import fr.uge.booqin.service.book.SelectionByOwnerBorrowingHistoryStrategy;
import fr.uge.booqin.utils.MockBookUtils;
import fr.uge.booqin.utils.MockUserUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.StreamSupport;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Import({ReservationService.class, LoanableBookService.class, LoanableBookServiceWithFailure.class,
        SelectionByOwnerBorrowingHistoryStrategy.class})
class ReservationServiceIntegrationTest {

    @Autowired
    private ReservationService reservationService;

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private TestEntityManager em;

    @Test
    void testCleanupExpiredReservations() {
        Book book = em.persist(MockBookUtils.fromName("Book 1"));
        Book book2 = em.persist(MockBookUtils.fromName("Book 2"));
        User user = em.persist(MockUserUtils.withUsername("user"));
        LoanableBook loanableBook = em.persist(new LoanableBook(book, user));
        LoanableBook loanableBook1 = em.persist(new LoanableBook(book2, user));
        Reservation expiredReservation = ReservationStrategy.CART.reserve(loanableBook, user);
        expiredReservation.setExpiresAt(LocalDateTime.now().minusDays(1)); // Expired
        expiredReservation= em.persist(expiredReservation);

        Reservation activeReservation = ReservationStrategy.CART.reserve(loanableBook1, user);
        activeReservation.setExpiresAt(LocalDateTime.now().plusDays(1)); // Not expired
        activeReservation= em.persist(activeReservation);

        reservationService.cleanupExpiredReservations();

        List<Reservation> remainingReservations = StreamSupport.stream(reservationRepository.findAll().spliterator(), false).toList();
        assertEquals(1, remainingReservations.size());
        assertEquals(activeReservation.getId(), remainingReservations.get(0).getId());
    }

    @Test
    void testCreateReservationForBook_Success() {
        Book book = em.persist(MockBookUtils.fromName("Java Programming"));
        User owner = em.persist(MockUserUtils.withUsername("Sami"));
        var borrower = em.persist(MockUserUtils.withUsername("Lionel"));
        var loanableBook = em.persist(new LoanableBook(book, owner));
        em.flush();

        Reservation reservation = reservationService.createReservationForBook(book.getId(), borrower, ReservationStrategy.CART);

        assertNotNull(reservation);
        assertEquals(loanableBook, reservation.getBook());
        assertTrue(reservationRepository.findById(reservation.getId()).isPresent());
    }

    @Test
    void testCreateReservationForBook_NoAvailableLoanableBooks() {
        Book book = em.persist(MockBookUtils.fromName("Java Programming"));
        User user = em.persist(MockUserUtils.withUsername("Sami"));
        em.flush();

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> reservationService.createReservationForBook(book.getId(), user, ReservationStrategy.CART)
        );
        assertEquals("Book not for loan at the moment", exception.getMessage());
    }

    @Test
    void testCreateReservationForBook_AllLoanableBooksReserved() {
        Book book = em.persist(MockBookUtils.fromName("Java Programming"));
        User owner = em.persist(MockUserUtils.withUsername("Sami"));
        var loanableBook = em.persist(new LoanableBook(book, owner));
        Reservation existingReservation = em.persist(ReservationStrategy.CART.reserve(loanableBook, owner));
        em.flush();

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> reservationService.createReservationForBook(book.getId(), owner, ReservationStrategy.CART)
        );
        assertEquals("Book not for loan at the moment", exception.getMessage());
    }

    @Test
    void testComputeLoanableBookSelection_Success() {
        Book book = em.persist(MockBookUtils.fromName("Java Programming"));
        User owner1 = em.persist(MockUserUtils.withUsername("Sami"));
        User owner2 = em.persist(MockUserUtils.withUsername("Yann"));
        var label1 = em.persist(new ShippingLabel(owner1, owner2));
        var label2 = em.persist(new ShippingLabel(owner1, owner1));
        em.persist(new Loan(owner1, owner2, book, PaymentType.CREDIT_CARD, label1));
        em.persist(new Loan(owner1, owner2, book, PaymentType.CREDIT_CARD, label1));
        em.persist(new Loan(owner1, owner1, book, PaymentType.CREDIT_CARD, label2));
        var loanableBook1 = em.persist(new LoanableBook(book, owner1));
        var loanableBook2 = em.persist(new LoanableBook(book, owner2));

        em.flush();

        Reservation reservation = reservationService.createReservationForBook(book.getId(), owner1, ReservationStrategy.CART);

        assertNotNull(reservation);
        assertEquals(reservation.getBook(), loanableBook2, "Expect to choose the user with the highest count of borrowings");
    }

    @Test
    void testDeleteReservationForLoanableBook_ReservationExists() {
        LoanableBook loanableBook = em.persist(new LoanableBook());
        User user = em.persist(MockUserUtils.withUsername("Sami"));
        var reservation = em.persist(ReservationStrategy.CART.reserve(loanableBook, user));
        em.flush();

        reservationService.deleteReservationForLoanableBook(loanableBook);

        Optional<Reservation> deletedReservation = reservationRepository.findReservationByBook(loanableBook);
        assertFalse(deletedReservation.isPresent());
    }
}