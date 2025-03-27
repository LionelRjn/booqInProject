package fr.uge.booqin.service.payment;

import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.model.Refund;
import com.stripe.param.PaymentIntentCreateParams;
import com.stripe.param.RefundCreateParams;
import fr.uge.booqin.service.cart.CartService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class PaymentService {

    private final String stripePrivateKey;
    private final CartService cartService;
    private final AmountCalculationStrategy amountCalculationStrategy;

    public PaymentService(@Value("${STRIPE_PRIVATE_KEY}") String stripePrivateKey, CartService cartService, AmountCalculationStrategy amountCalculationStrategy) {
        this.stripePrivateKey = stripePrivateKey;
        this.cartService = cartService;
        this.amountCalculationStrategy = amountCalculationStrategy;
    }

    public PaymentIntent createPaymentIntent(String username) throws StripeException {
        Stripe.apiKey = stripePrivateKey;
        long amount = amountCalculationStrategy.calculateAmount(username) * 100L; // * 100 because stripe amount is in cents while amount is in euros
        var params = PaymentIntentCreateParams.builder()
                .setAmount(amount)
                .setCurrency("EUR")
                .addPaymentMethodType("card")
                .build();
        return PaymentIntent.create(params);
    }

    public boolean attemptToConfirmPayment(String username, String paymentIntentId) throws StripeException {
        if (!cartService.validateUserCart(username)) {
            RefundCreateParams refundCreateParams = RefundCreateParams.builder().setPaymentIntent(paymentIntentId).build();
            Refund.create(refundCreateParams);
            return false;
        }
        return true;
    }
}
