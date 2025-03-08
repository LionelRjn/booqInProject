package fr.uge.booqin.service.cart;

import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.cart.Cart;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.repository.book.BookRepository;
import fr.uge.booqin.repository.cart.CartRepository;
import fr.uge.booqin.repository.user.UserRepository;
import fr.uge.booqin.rest.book.BookNotFoundException;
import fr.uge.booqin.utils.MockBookUtils;
import fr.uge.booqin.utils.MockUserUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartServiceUnitTest {

    @Mock
    private CartRepository cartRepository;

    @Mock
    private BookRepository bookRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ReservationService reservationService;

    @InjectMocks
    private CartService cartService;

    @Test
    void testAddBookToUserCart_Success() {
        String username = "john_doe";
        Long bookId = 1L;

        User user = MockUserUtils.withUsername(username);
        user.setId(1L);

        Book book = MockBookUtils.fromName("Java Programming");
        book.setId(bookId);

        Cart cart = new Cart(user);

        when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));
        when(bookRepository.findById(bookId)).thenReturn(Optional.of(book));
        when(cartRepository.findOwnerCart(user.getId())).thenReturn(Optional.of(cart));

        cartService.addBookToUserCart(username, bookId);

        verify(reservationService, times(1)).createReservationForBook(bookId);
        verify(cartRepository, times(1)).save(cart);
        assertTrue(cart.getItems().contains(book));
    }

    @Test
    void testAddBookToUserCart_UserNotFound() {
        String username = "non_existent_user";
        Long bookId = 1L;

        when(userRepository.findByUsername(username)).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class, () -> cartService.addBookToUserCart(username, bookId));
        verify(reservationService, never()).createReservationForBook(anyLong());
        verify(cartRepository, never()).save(any(Cart.class));
    }

    @Test
    void testAddBookToUserCart_BookNotFound() {
        String username = "john_doe";
        Long bookId = 1L;

        User user = MockUserUtils.withUsername(username);
        user.setId(1L);

        when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));
        when(bookRepository.findById(bookId)).thenReturn(Optional.empty());

        assertThrows(BookNotFoundException.class, () -> cartService.addBookToUserCart(username, bookId));
        verify(reservationService, never()).createReservationForBook(anyLong());
        verify(cartRepository, never()).save(any(Cart.class));
    }

    @Test
    void testRemoveBookFromUserCart_Success() {
        String username = "john_doe";
        Long bookId = 1L;

        User user = MockUserUtils.withUsername(username);
        user.setId(1L);

        Book book = MockBookUtils.fromName("Java Programming");
        book.setId(bookId);

        Cart cart = new Cart(user);
        cart.getItems().add(book);

        when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));
        when(bookRepository.findById(bookId)).thenReturn(Optional.of(book));
        when(cartRepository.findOwnerCart(user.getId())).thenReturn(Optional.of(cart));

        cartService.removeBookFromUserCart(username, bookId);

        verify(cartRepository, times(1)).save(cart);
        assertFalse(cart.getItems().contains(book));
    }

    @Test
    void testClearUserCart_Success() {
        String username = "john_doe";

        User user = MockUserUtils.withUsername(username);
        user.setId(1L);

        Book book1 = MockBookUtils.fromName("Java Programming");
        book1.setId(1L);
        Book book2 = MockBookUtils.fromName("C# Programming");
        book2.setId(2L);

        Cart cart = new Cart(user);
        cart.getItems().add(book1);
        cart.getItems().add(book2);

        when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));
        when(cartRepository.findOwnerCart(user.getId())).thenReturn(Optional.of(cart));

        cartService.clearUserCart(username);

        verify(cartRepository, times(1)).save(cart);
        assertTrue(cart.getItems().isEmpty());
    }
}