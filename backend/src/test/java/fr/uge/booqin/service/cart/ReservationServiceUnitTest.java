package fr.uge.booqin.service.cart;


import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.book.Loan;
import fr.uge.booqin.hibernate.entity.book.LoanableBook;
import fr.uge.booqin.hibernate.entity.cart.Reservation;
import fr.uge.booqin.repository.book.LoanRepository;
import fr.uge.booqin.repository.book.LoanableBookRepository;
import fr.uge.booqin.repository.cart.ReservationRepository;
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
    private LoanRepository loanRepository;

    @InjectMocks
    private ReservationService reservationService;

    @Test
    void testCreateReservationForBook_Success() {
        var user = MockUserUtils.withUsername("Yann");
        user.setId(1L);
        var user2 = MockUserUtils.withUsername("Sami");
        user2.setId(2L);
        var book = MockBookUtils.fromName("Java Programming");
        book.setId(1L);
        LoanableBook loanableBook = new LoanableBook(book, user);
        loanableBook.setId(1L);
        when(loanableBookRepository.findAllAvailableLoanableBook(anyLong())).thenReturn(Set.of(loanableBook));
        when(reservationRepository.findReservationByBook(any())).thenReturn(Optional.empty());
        when(loanRepository.findAllByBorrowerIdFetchBookAndOwner(anyLong())).thenReturn(Collections.emptyList());
        when(reservationRepository.save(any(Reservation.class))).thenReturn(new Reservation(loanableBook));

        Reservation reservation = reservationService.createReservationForBook(1L);

        assertNotNull(reservation);
        assertEquals(loanableBook, reservation.getBook());
        verify(reservationRepository, times(1)).save(any());
    }

    @Test
    void testCreateReservationForBook_NoAvailableLoanableBooks() {
        Long bookId = 1L;
        when(loanableBookRepository.findAllAvailableLoanableBook(bookId)).thenReturn(Set.of());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> reservationService.createReservationForBook(bookId)
        );
        assertEquals("Book not for loan at the moment", exception.getMessage());
        verify(reservationRepository, never()).save(any(Reservation.class));
    }

    @Test
    void testCreateReservationForBook_AllLoanableBooksReserved() {
        Long bookId = 1L;
        LoanableBook loanableBook = new LoanableBook();
        when(loanableBookRepository.findAllAvailableLoanableBook(bookId)).thenReturn(Set.of(loanableBook));
        when(reservationRepository.findReservationByBook(loanableBook)).thenReturn(Optional.of(new Reservation(loanableBook)));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> reservationService.createReservationForBook(bookId)
        );
        assertEquals("Book not for loan at the moment", exception.getMessage());
        verify(reservationRepository, never()).save(any(Reservation.class));
    }

    @Test
    void testDeleteReservationForLoanableBook_ReservationExists() {
        LoanableBook loanableBook = new LoanableBook();
        Reservation reservation = new Reservation();
        when(reservationRepository.findReservationByBook(loanableBook)).thenReturn(Optional.of(reservation));

        reservationService.deleteReservationForLoanableBook(loanableBook);

        verify(reservationRepository, times(1)).findReservationByBook(loanableBook);
        verify(reservationRepository, times(1)).delete(reservation);
    }

    @Test
    void testDeleteReservationForLoanableBook_ReservationDoesNotExist() {
        LoanableBook loanableBook = new LoanableBook();
        when(reservationRepository.findReservationByBook(loanableBook)).thenReturn(Optional.empty());

        reservationService.deleteReservationForLoanableBook(loanableBook);

        verify(reservationRepository, times(1)).findReservationByBook(loanableBook);
        verify(reservationRepository, never()).delete(any(Reservation.class));
    }
}
