package fr.uge.booqin.controller.cart;

import com.stripe.model.PaymentIntent;
import fr.uge.booqin.controller.payment.PaymentController;
import fr.uge.booqin.hibernate.entity.cart.ReservationStrategy;
import fr.uge.booqin.service.cart.CartService;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class CartControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CartService cartService;

    @InjectMocks
    private CartController cartController;

    @Test
    void testAddToCart_AuthenticatedUser() throws Exception {
        Long bookId = 1L;

        mockMvc.perform(get("/cart/add-to-cart/{id}", bookId)
                .with(user("testUser").password("password")))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/books/" + bookId));
    }

    @Test
    void testAddToCart_UnauthenticatedUser() throws Exception {
        Long bookId = 1L;

        mockMvc.perform(get("/cart/add-to-cart/{id}", bookId))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        verify(cartService, never()).addBookToUserCart(anyString(), anyLong(), any());
    }

    @Test
    void testRemoveFromCart_AuthenticatedUser() throws Exception {
        Long bookId = 1L;

        mockMvc.perform(get("/cart/remove/{id}", bookId)
                .with(user("testUser").password("password")))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/cart"));
    }

    @Test
    void testRemoveFromCart_UnauthenticatedUser() throws Exception {
        Long bookId = 1L;

        mockMvc.perform(get("/cart/remove/{id}", bookId))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void testGetUserCart_AuthenticatedUser() throws Exception {
        mockMvc.perform(get("/cart")
                .with(user("testUser").password("password")))
                .andExpect(status().isOk())
                .andExpect(view().name("cart/cart"));
    }

    @Test
    void testGetUserCart_UnauthenticatedUser() throws Exception {
        mockMvc.perform(get("/cart"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        verify(cartService, never()).getUserCart(anyString());
    }
}
