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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReservationServiceUnitTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private ReservationService reservationService;

    @Test
    void testCreateReservationForBook() {
        Long bookId = 1L;
        Book book = new Book();
        book.setId(bookId);
        when(bookRepository.findById(bookId)).thenReturn(Optional.of(book));

        Reservation reservation = new Reservation(book);
        when(reservationRepository.save(Mockito.any())).thenReturn(reservation);

        Reservation createdReservation = reservationService.createReservationForBook(bookId);

        Assertions.assertNotNull(createdReservation);
        assertEquals(book, createdReservation.getBook());
        Mockito.verify(bookRepository, times(1)).findById(bookId);
        Mockito.verify(reservationRepository, times(1)).save(Mockito.any());
    }

    @Test
    void testCreateReservationForBook_BookNotFound() {
        Long bookId = 1L;
        when(bookRepository.findById(bookId)).thenReturn(Optional.empty());

        Assertions.assertThrows(BookNotFoundException.class, () -> reservationService.createReservationForBook(bookId));
        Mockito.verify(bookRepository, times(1)).findById(bookId);
        Mockito.verifyNoInteractions(reservationRepository);
    }
}
