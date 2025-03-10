package fr.uge.booqin.rest.cart;

import com.stripe.exception.StripeException;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.model.book.BookDetailsDTO;
import fr.uge.booqin.model.cart.CartDetailsDTO;
import fr.uge.booqin.rest.book.BookNotFoundException;
import fr.uge.booqin.service.book.BookService;
import fr.uge.booqin.service.cart.CartService;
import fr.uge.booqin.service.payment.PaymentService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;

@RestController
@AllArgsConstructor
@RequestMapping("/api/v1")
public class CartRestController {

    private final CartService cartService;
    private final BookService bookService;

    @GetMapping("/cart")
    public CartDetailsDTO getUserCart(@AuthenticationPrincipal User user) {
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Authentication is required");
        }
        var cart = cartService.getUserCart(user.getUsername());
        System.err.println(cart.getItems());
        var c = CartDetailsDTO.from(cart);
        System.err.println(c.items());
        return c;
    }

    @PostMapping("/cart/remove/{id}")
    public CartDetailsDTO removeBookFromUserCart(@AuthenticationPrincipal User user, @PathVariable("id") Long id) {
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Authentication is required");
        }
        return CartDetailsDTO.from(cartService.removeBookFromUserCart(user.getUsername(), id));
    }

    @PostMapping("/cart/add/{id}")
    public BookDetailsDTO addBookToUserCart(@AuthenticationPrincipal User user, @PathVariable("id") Long id) {
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Authentication is required");
        }
        cartService.addBookToUserCart(user.getUsername(), id);
        return BookDetailsDTO.from(bookService.findById(id).orElseThrow(() -> new BookNotFoundException(id)));
    }
}
