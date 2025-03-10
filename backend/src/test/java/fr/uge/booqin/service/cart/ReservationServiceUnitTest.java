package fr.uge.booqin.service.cart;


import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.book.LoanableBook;
import fr.uge.booqin.hibernate.entity.cart.Reservation;
import fr.uge.booqin.repository.book.BookRepository;
import fr.uge.booqin.repository.book.LoanableBookRepository;
import fr.uge.booqin.repository.cart.ReservationRepository;
import fr.uge.booqin.rest.book.BookNotFoundException;
import fr.uge.booqin.utils.MockUserUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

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

    @InjectMocks
    private ReservationService reservationService;

    @Test
    void testCreateReservationForBook_Success() {
        Long id = 1L;
        Book book = new Book();
        var user = MockUserUtils.withUsername("yann");
        var loanableBook = new LoanableBook(book, user);
        loanableBook.setId(id);

        when(loanableBookRepository.findAllByBookId(id)).thenReturn(Set.of(loanableBook));
        when(reservationRepository.findReservationByBook(loanableBook)).thenReturn(Optional.empty());

        Reservation reservation = new Reservation(loanableBook);
        when(reservationRepository.save(Mockito.any(Reservation.class))).thenReturn(reservation);

        Reservation createdReservation = reservationService.createReservationForBook(id);

        assertNotNull(createdReservation);
        assertEquals(loanableBook, createdReservation.getBook());
        verify(loanableBookRepository, times(1)).findAllByBookId(id);
        verify(reservationRepository, times(1)).findReservationByBook(loanableBook);
        verify(reservationRepository, times(1)).save(Mockito.any());
    }

    @Test
    void testCreateReservationForBook_BookAlreadyReserved() {
        Long id = 1L;
        Book book = new Book();
        var user = MockUserUtils.withUsername("yann");
        var loanableBook = new LoanableBook(book, user);
        loanableBook.setId(id);

        when(loanableBookRepository.findAllByBookId(id)).thenReturn(Set.of(loanableBook));
        when(reservationRepository.findReservationByBook(loanableBook)).thenReturn(Optional.of(new Reservation(loanableBook)));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> reservationService.createReservationForBook(id)
        );
        assertEquals("Book already reserved", exception.getMessage());

        verify(loanableBookRepository, times(1)).findAllByBookId(id);
        verify(reservationRepository, times(1)).findReservationByBook(loanableBook);
        verify(reservationRepository, never()).save(Mockito.any());
    }

    @Test
    void testCreateReservationForBook_LoanableBookNotFound() {
        Long id = 1L;
        when(loanableBookRepository.findAllByBookId(id)).thenReturn(Set.of());

        var exception = assertThrows(
                IllegalArgumentException.class,
                () -> reservationService.createReservationForBook(id)
        );
        assertEquals("Book not for loan at the moment", exception.getMessage());

        verify(loanableBookRepository, times(1)).findAllByBookId(id);
        verifyNoInteractions(reservationRepository);
    }
}
