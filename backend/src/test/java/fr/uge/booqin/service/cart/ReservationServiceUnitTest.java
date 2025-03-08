package fr.uge.booqin.service.cart;


import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.cart.Reservation;
import fr.uge.booqin.repository.book.BookRepository;
import fr.uge.booqin.repository.cart.ReservationRepository;
import fr.uge.booqin.rest.book.BookNotFoundException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationServiceUnitTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private ReservationService reservationService;

    @Test
    void testCreateReservationForBook_Success() {
        Long bookId = 1L;
        Book book = new Book();
        book.setId(bookId);

        when(bookRepository.findById(bookId)).thenReturn(Optional.of(book));
        when(reservationRepository.findReservationByBook(book)).thenReturn(Optional.empty());

        Reservation reservation = new Reservation(book);
        when(reservationRepository.save(Mockito.any(Reservation.class))).thenReturn(reservation);

        Reservation createdReservation = reservationService.createReservationForBook(bookId);

        assertNotNull(createdReservation);
        assertEquals(book, createdReservation.getBook());
        verify(bookRepository, times(1)).findById(bookId);
        verify(reservationRepository, times(1)).findReservationByBook(book);
        verify(reservationRepository, times(1)).save(Mockito.any());
    }

    @Test
    void testCreateReservationForBook_BookAlreadyReserved() {
        Long bookId = 1L;
        Book book = new Book();
        book.setId(bookId);

        when(bookRepository.findById(bookId)).thenReturn(Optional.of(book));
        when(reservationRepository.findReservationByBook(book)).thenReturn(Optional.of(new Reservation(book)));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> reservationService.createReservationForBook(bookId)
        );
        assertEquals("Book already reserved", exception.getMessage());

        verify(bookRepository, times(1)).findById(bookId);
        verify(reservationRepository, times(1)).findReservationByBook(book);
        verify(reservationRepository, never()).save(Mockito.any());
    }

    @Test
    void testCreateReservationForBook_BookNotFound() {
        Long bookId = 1L;
        when(bookRepository.findById(bookId)).thenReturn(Optional.empty());

        BookNotFoundException exception = assertThrows(
                BookNotFoundException.class,
                () -> reservationService.createReservationForBook(bookId)
        );
        assertEquals("Could not find book with id " + bookId, exception.getMessage());

        verify(bookRepository, times(1)).findById(bookId);
        verifyNoInteractions(reservationRepository);
    }
}
