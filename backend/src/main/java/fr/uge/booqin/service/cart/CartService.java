package fr.uge.booqin.service.cart;

import fr.uge.booqin.hibernate.entity.cart.Cart;
import fr.uge.booqin.repository.book.BookRepository;
import fr.uge.booqin.repository.cart.CartRepository;
import fr.uge.booqin.repository.user.UserRepository;
import fr.uge.booqin.rest.book.BookNotFoundException;
import lombok.AllArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

/// <summary>
/// The `CartService` class is a service layer component responsible for managing
/// operations related to user shopping carts.
/// </summary>
@Service
@AllArgsConstructor()
public class CartService {
    private final CartRepository cartRepository;
    private final BookRepository bookRepository;
    private final ReservationService reservationService;
    private final UserRepository userRepository;

    /// <summary>
    /// Adds a book to the cart of a specific user. If the cart does not exist, it creates a new one.
    /// Also creates a reservation for the book to prevent it from being reserved by others.
    /// </summary>
    /// <param name="username">The username of the user. Must not be null.</param>
    /// <param name="bookId">The ID of the book to add to the cart. Must not be null.</param>
    /// <exception cref="UsernameNotFoundException">Thrown if no user is found with the provided username.</exception>
    /// <exception cref="BookNotFoundException">Thrown if no book is found with the provided ID.</exception>
    @Transactional
    public Cart addBookToUserCart(String username, Long bookId) {
        Objects.requireNonNull(username);
        Objects.requireNonNull(bookId);
        var user = userRepository.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException(username));
        var reservation = reservationService.createReservationForBook(bookId);
        var cart = cartRepository.findOwnerCart(user.getId()).orElse(new Cart(user));
        cart.getItems().add(reservation.getBook());
        return cartRepository.save(cart);
    }

    /// <summary>
    /// Removes a book from the cart of a specific user. If the cart does not exist, it creates a new one.
    /// </summary>
    /// <param name="username">The username of the user. Must not be null.</param>
    /// <param name="bookId">The ID of the book to remove from the cart. Must not be null.</param>
    /// <exception cref="UsernameNotFoundException">Thrown if no user is found with the provided username.</exception>
    /// <exception cref="BookNotFoundException">Thrown if no book is found with the provided ID.</exception>
    @Transactional
    public Cart removeBookFromUserCart(String username, Long bookId) {
        Objects.requireNonNull(username);
        Objects.requireNonNull(bookId);
        var user = userRepository.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException(username));
        var cart = cartRepository.findOwnerCart(user.getId()).orElse(new Cart(user));
        cart.getItems().remove(bookRepository.findById(bookId).orElseThrow(() -> new BookNotFoundException(bookId)));
        return cartRepository.save(cart);
    }

    /// <summary>
    /// Clears all books from the cart of a specific user. If the cart does not exist, it creates a new one.
    /// </summary>
    /// <param name="username">The username of the user. Must not be null.</param>
    /// <exception cref="UsernameNotFoundException">Thrown if no user is found with the provided username.</exception>
    @Transactional
    public Cart clearUserCart(String username) {
        Objects.requireNonNull(username);
        var user = userRepository.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException(username));
        var cart = cartRepository.findOwnerCart(user.getId()).orElse(new Cart(user));
        cart.getItems().clear();
        return cartRepository.save(cart);
    }

    /// <summary>
    /// Retrieve the cart of a specific user. If the cart does not exist, it creates a new one.
    /// </summary>
    /// <param name="username">The username of the user. Must not be null.</param>
    /// <exception cref="UsernameNotFoundException">Thrown if no user is found with the provided username.</exception>
    @Transactional
    public Cart getUserCart(String username) {
        Objects.requireNonNull(username);
        var user = userRepository.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException(username));
        var cart = cartRepository.findOwnerCart(user.getId());
        if (cart.isPresent()) {
            return cart.orElseThrow();
        }
        var newCart = new Cart(user);
        cartRepository.save(newCart);
        return newCart;
    }


}