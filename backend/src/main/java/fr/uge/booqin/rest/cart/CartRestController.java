package fr.uge.booqin.rest.cart;

import com.stripe.exception.StripeException;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.model.book.BookDetailsDTO;
import fr.uge.booqin.model.cart.CartDetailsDTO;
import fr.uge.booqin.rest.book.BookNotFoundException;
import fr.uge.booqin.service.book.BookService;
import fr.uge.booqin.service.book.LoanableBookService;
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
    private final LoanableBookService loanableBookService;

    @GetMapping("/cart")
    @ResponseStatus(HttpStatus.OK)
    public CartDetailsDTO getUserCart(@AuthenticationPrincipal User user) {
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentication is required");
        }
        var cart = cartService.getUserCart(user.getUsername());
        return CartDetailsDTO.from(cart);
    }

    @PostMapping("/cart/remove/{id}")
    @ResponseStatus(HttpStatus.OK)
    public CartDetailsDTO removeBookFromUserCart(@AuthenticationPrincipal User user, @PathVariable("id") Long id) {
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentication is required");
        }
        return CartDetailsDTO.from(cartService.removeBookFromUserCart(user.getUsername(), id));
    }

    @PostMapping("/cart/add/{id}")
    @ResponseStatus(HttpStatus.CREATED)
    public BookDetailsDTO addBookToUserCart(@AuthenticationPrincipal User user, @PathVariable("id") Long id) {
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentication is required");
        }
        cartService.addBookToUserCart(user.getUsername(), id);
        return bookService.getBookDetails(user.getUsername(), id);
    }
}
