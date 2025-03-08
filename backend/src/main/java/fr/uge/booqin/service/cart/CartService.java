package fr.uge.booqin.service.cart;

import fr.uge.booqin.hibernate.entity.cart.Cart;
import fr.uge.booqin.hibernate.entity.cart.Reservation;
import fr.uge.booqin.repository.book.BookRepository;
import fr.uge.booqin.repository.cart.CartRepository;
import fr.uge.booqin.repository.cart.ReservationRepository;
import fr.uge.booqin.repository.user.UserRepository;
import fr.uge.booqin.rest.book.BookNotFoundException;
import lombok.AllArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

@Service
@AllArgsConstructor()
public class CartService {
    private final CartRepository cartRepository;
    private final BookRepository bookRepository;
    private final ReservationService reservationService;
    private final UserRepository userRepository;

    @Transactional
    public void addBookToUserCart(String username, Long bookId) {
        Objects.requireNonNull(username);
        Objects.requireNonNull(bookId);
        var user = userRepository.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException(username));
        reservationService.createReservationForBook(bookId);
        var cart = cartRepository.findOwnerCart(user.getId()).orElse(cartRepository.save(new Cart(user)));
        cart.getItems().add(bookRepository.findById(bookId).orElseThrow(() -> new BookNotFoundException(bookId)));
        cartRepository.save(cart);
    }

}