package fr.uge.booqin.service.cart;


import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.book.Loan;
import fr.uge.booqin.hibernate.entity.book.LoanableBook;
import fr.uge.booqin.hibernate.entity.cart.Reservation;
import fr.uge.booqin.hibernate.entity.cart.ReservationStrategy;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.model.book.BookDetailsDTO;
import fr.uge.booqin.repository.book.BookRepository;
import fr.uge.booqin.repository.book.LoanRepository;
import fr.uge.booqin.repository.book.LoanableBookRepository;
import fr.uge.booqin.repository.cart.ReservationRepository;
import fr.uge.booqin.service.book.BookService;
import fr.uge.booqin.service.book.LoanableBookService;
import fr.uge.booqin.utils.MockBookUtils;
import fr.uge.booqin.utils.MockUserUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationServiceUnitTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private LoanableBookRepository loanableBookRepository;

    @Mock
    private LoanableBookService loanableBookService;

    @Mock
    private LoanRepository loanRepository;

    @InjectMocks
    private ReservationService reservationService;

    @Test
    void testCreateReservationForBook_AllLoanableBooksReserved() {
        Long bookId = 1L;
        LoanableBook loanableBook = new LoanableBook();
        when(loanableBookService.findBestLoanableBookCandidate(any(), anyLong())).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> reservationService.createReservationForBook(bookId, MockUserUtils.withUsername("Yann"), ReservationStrategy.CART)
        );
        assertEquals("Book not for loan at the moment", exception.getMessage());
        verify(reservationRepository, never()).save(any(Reservation.class));
        verifyNoInteractions(loanableBookRepository);
        verifyNoInteractions(loanRepository);
    }

    @Test
    void testCreateReservationForBook_Success() {
        Long bookId = 1L;
        User user = new User();
        user.setId(1L);
        Book book = new Book();
        book.setId(bookId);
        LoanableBook loanableBook = new LoanableBook(book, user);

        when(loanableBookService.findBestLoanableBookCandidate(any(), anyLong())).thenReturn(Optional.of(loanableBook));
        when(reservationRepository.save(any())).thenReturn(ReservationStrategy.CART.reserve(loanableBook, user));

        Reservation reservation = reservationService.createReservationForBook(bookId, user, ReservationStrategy.CART);

        assertNotNull(reservation);
        assertEquals(loanableBook, reservation.getBook());
        assertEquals(user, reservation.getUser());
    }

    @Test
    void testCreateReservationForBook_NoAvailableLoanableBooks() {
        Long bookId = 1L;
        User user = new User();
        user.setId(1L);

        when(loanableBookService.findBestLoanableBookCandidate(any(), anyLong())).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> reservationService.createReservationForBook(bookId, user, ReservationStrategy.CART)
        );
        assertEquals("Book not for loan at the moment", exception.getMessage());
        verify(reservationRepository, never()).save(any(Reservation.class));
    }

    @Test
    void testDeleteReservationForLoanableBook_ReservationExists() {
        LoanableBook loanableBook = new LoanableBook();
        loanableBook.setId(1L);
        Book book = new Book();
        book.setId(1L);
        loanableBook.setBook(book);
        Reservation reservation = new Reservation();
        reservation.setBook(loanableBook);

        when(reservationRepository.findReservationByBook(loanableBook)).thenReturn(Optional.of(reservation));

        reservationService.deleteReservationForLoanableBook(loanableBook);

        verify(reservationRepository, times(1)).delete(reservation);
    }

    @Test
    void testDeleteReservationForLoanableBook_ReservationDoesNotExist() {
        LoanableBook loanableBook = new LoanableBook();
        loanableBook.setId(1L);

        when(reservationRepository.findReservationByBook(loanableBook)).thenReturn(Optional.empty());

        reservationService.deleteReservationForLoanableBook(loanableBook);

        verify(reservationRepository, never()).delete(any(Reservation.class));
    }

    @Test
    void testIsLoanableBookAvailableForUser_NoReservation() {
        LoanableBook loanableBook = new LoanableBook();
        User user = new User();

        when(reservationRepository.findReservationByBook(loanableBook)).thenReturn(Optional.empty());

        boolean isAvailable = reservationService.isLoanableBookAvailableForUser(loanableBook, user);

        assertTrue(isAvailable);
        verify(reservationRepository, times(1)).findReservationByBook(loanableBook);
    }

    @Test
    void testIsLoanableBookAvailableForUser_ReservationBySameUser() {
        LoanableBook loanableBook = new LoanableBook();
        User user = new User();
        user.setId(1L);

        Reservation reservation = new Reservation();
        reservation.setUser(user);

        when(reservationRepository.findReservationByBook(loanableBook)).thenReturn(Optional.of(reservation));

        boolean isAvailable = reservationService.isLoanableBookAvailableForUser(loanableBook, user);

        assertTrue(isAvailable);
        verify(reservationRepository, times(1)).findReservationByBook(loanableBook);
    }

    @Test
    void testIsLoanableBookAvailableForUser_ReservationByDifferentUser() {
        LoanableBook loanableBook = new LoanableBook();
        User user1 = new User();
        user1.setId(1L);

        User user2 = new User();
        user2.setId(2L);

        Reservation reservation = new Reservation();
        reservation.setUser(user2);

        when(reservationRepository.findReservationByBook(loanableBook)).thenReturn(Optional.of(reservation));

        boolean isAvailable = reservationService.isLoanableBookAvailableForUser(loanableBook, user1);

        assertFalse(isAvailable);
        verify(reservationRepository, times(1)).findReservationByBook(loanableBook);
    }
}
