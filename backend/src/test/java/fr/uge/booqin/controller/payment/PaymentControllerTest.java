package fr.uge.booqin.controller.payment;

import com.stripe.model.PaymentIntent;
import fr.uge.booqin.service.payment.PaymentRecordService;
import fr.uge.booqin.service.payment.PaymentService;
import fr.uge.booqin.utils.MockUserUtils;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class PaymentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    PaymentService paymentService;

    @MockitoBean
    PaymentRecordService paymentRecordService;

    // Test for GET /payment-form
    @Test
    public void testGetPaymentForm_Success() throws Exception {
        String clientSecret = "test_client_secret";

        PaymentIntent paymentIntent = Mockito.mock(PaymentIntent.class);
        when(paymentIntent.getClientSecret()).thenReturn(clientSecret);
        when(paymentService.createPaymentIntent(Mockito.anyString())).thenReturn(paymentIntent);

        mockMvc.perform(get("/payment-form").with(user("yann").password("pswd").roles("USER")))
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
        when(paymentIntent.getAmount()).thenReturn(600L);
        when(paymentIntent.getCurrency()).thenReturn("EUR");
        when(paymentIntent.getId()).thenReturn(paymentIntentId);



        try (var mock = mockStatic(PaymentIntent.class)) {
            mock.when(() -> PaymentIntent.retrieve(anyString())).thenReturn(paymentIntent);
            when(paymentService.attemptToConfirmPayment(Mockito.anyString(), Mockito.anyString())).thenReturn(true);

            mockMvc.perform(get("/payment-status")
                            .with(user(MockUserUtils.withUserRole()))
                            .param("payment_intent", paymentIntentId)
                            .param("payment_intent_client_secret", clientSecret))
                    .andExpect(status().isOk())
                    .andExpect(view().name("payment/payment-status"))
                    .andExpect(model().attribute("success", true));
        }
    }

    // Test for GET /payment-status with failed payment
    @Test
    public void testGetPaymentStatus_Failed() throws Exception {
        String paymentIntentId = "test_payment_intent_id";
        String clientSecret = "test_client_secret";

        PaymentIntent paymentIntent = Mockito.mock(PaymentIntent.class);
        when(paymentIntent.getStatus()).thenReturn("succeeded");
        when(paymentIntent.getAmount()).thenReturn(600L);
        when(paymentIntent.getCurrency()).thenReturn("EUR");
        when(paymentIntent.getId()).thenReturn(paymentIntentId);

        try (var mock = mockStatic(PaymentIntent.class)) {
            mock.when(() -> PaymentIntent.retrieve(anyString())).thenReturn(paymentIntent);

            when(paymentService.attemptToConfirmPayment(Mockito.anyString(), Mockito.anyString())).thenReturn(false);

            mockMvc.perform(get("/payment-status")
                            .with(user("yann").password("pswd").roles("USER"))
                            .param("payment_intent", paymentIntentId)
                            .param("payment_intent_client_secret", clientSecret))
                    .andExpect(status().isOk())
                    .andExpect(view().name("payment/payment-status"))
                    .andExpect(model().attribute("success", false));
        }
    }
}
