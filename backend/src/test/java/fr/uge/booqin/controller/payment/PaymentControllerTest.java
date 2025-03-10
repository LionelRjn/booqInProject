package fr.uge.booqin.controller.payment;

import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.param.PaymentIntentCreateParams;
import fr.uge.booqin.controller.home.HomeController;
import fr.uge.booqin.model.search.Search;
import fr.uge.booqin.model.search.SearchCriteria;
import fr.uge.booqin.service.book.BookService;
import fr.uge.booqin.service.collection.CollectionService;
import fr.uge.booqin.service.payment.PaymentService;
import fr.uge.booqin.service.user.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Collections;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class PaymentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    PaymentService paymentService;

    @InjectMocks
    private PaymentController paymentController;

    // Test for GET /payment-form
    @Test
    public void testGetPaymentForm_Success() throws Exception {
        String clientSecret = "test_client_secret";
        PaymentIntent paymentIntent = Mockito.mock(PaymentIntent.class);
        when(paymentIntent.getClientSecret()).thenReturn(clientSecret);

        when(paymentService.createPaymentIntent(Mockito.anyString())).thenReturn(paymentIntent);

        mockMvc.perform(get("/payment-form").with(user("yann").password("pswd")))
                .andExpect(status().isOk())
                .andExpect(view().name("payment/payment-form"))
                .andExpect(model().attribute("client_secret", clientSecret))
                .andExpect(model().attributeExists("stripe_public_key"));
    }

    // Test for GET /payment-status with successful payment
    @Test
    public void testGetPaymentStatus_Success() throws Exception {
        String paymentIntentId = "test_payment_intent_id";
        String clientSecret = "test_client_secret";

        PaymentIntent paymentIntent = Mockito.mock(PaymentIntent.class);
        when(paymentIntent.getStatus()).thenReturn("succeeded");

        when(paymentService.retrievePaymentIntent(Mockito.anyString(), Mockito.anyString())).thenReturn(paymentIntent);

        mockMvc.perform(get("/payment-status")
                        .with(user("yann").password("pswd"))
                        .param("payment_intent", paymentIntentId)
                        .param("payment_intent_client_secret", clientSecret))
                .andExpect(status().isOk())
                .andExpect(view().name("payment/payment-status"))
                .andExpect(model().attribute("success", true));
    }

    // Test for GET /payment-status with failed payment
    @Test
    public void testGetPaymentStatus_Failed() throws Exception {
        String paymentIntentId = "test_payment_intent_id";
        String clientSecret = "test_client_secret";

        PaymentIntent paymentIntent = Mockito.mock(PaymentIntent.class);
        when(paymentIntent.getStatus()).thenReturn("failed");

        when(paymentService.retrievePaymentIntent(Mockito.anyString(), Mockito.anyString())).thenReturn(paymentIntent);

        mockMvc.perform(get("/payment-status")
                        .with(user("yann").password("pswd"))
                        .param("payment_intent", paymentIntentId)
                        .param("payment_intent_client_secret", clientSecret))
                .andExpect(status().isOk())
                .andExpect(view().name("payment/payment-status"))
                .andExpect(model().attribute("success", false));
    }

    // Test for GET /payment-status with PaymentIntent not found
    @Test
    public void testGetPaymentStatus_PaymentIntentNotFound() throws Exception {
        String paymentIntentId = "test_payment_intent_id";
        String clientSecret = "test_client_secret";

        when(paymentService.retrievePaymentIntent(Mockito.anyString(), Mockito.anyString())).thenReturn(null);

        mockMvc.perform(get("/payment-status")
                        .with(user("yann").password("pswd"))
                        .param("payment_intent", paymentIntentId)
                        .param("payment_intent_client_secret", clientSecret))
                .andExpect(status().isNotFound());
    }
}
