package fr.uge.booqin.service.payment;

import fr.uge.booqin.hibernate.entity.book.LoanableBook;
import fr.uge.booqin.hibernate.entity.cart.Cart;
import fr.uge.booqin.service.cart.CartService;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SimpleDeliveryAmountStrategyTest {

    @Mock
    private CartService cartService;

    @InjectMocks
    private SimpleDeliveryAmountStrategy strategy;


    @Test
    void testCalculateAmount_EmptyCart() {
        String username = "testuser";
        Cart cart = new Cart();
        when(cartService.getUserCart(username)).thenReturn(cart);

        long amount = strategy.calculateAmount(username);

        assertEquals(0L, amount);
    }

    @Test
    void testCalculateAmount_OneItem() {
        String username = "testuser";
        Cart cart = new Cart();
        cart.setItems(Set.of(new LoanableBook()));
        when(cartService.getUserCart(username)).thenReturn(cart);

        long amount = strategy.calculateAmount(username);

        assertEquals(6L, amount);
    }

    @Test
    void testCalculateAmount_MultipleItems() {
        String username = "testuser";
        Cart cart = new Cart();
        cart.setItems(Set.of(new LoanableBook(), new LoanableBook(), new LoanableBook()));
        when(cartService.getUserCart(username)).thenReturn(cart);

        long amount = strategy.calculateAmount(username);

        assertEquals(18L, amount);
    }

    @Test
    void testCalculateAmount_NullUsername() {
        assertThrows(NullPointerException.class, () -> strategy.calculateAmount(null));
    }
}