package fr.uge.booqin.service.payment;

import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.param.PaymentIntentCreateParams;
import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.model.search.Search;
import fr.uge.booqin.repository.collection.CollectionRepository;
import fr.uge.booqin.service.book.BookService;
import fr.uge.booqin.service.cart.CartService;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

@Service
public class PaymentService {
    private static final int DELIVERY_AMOUNT = 6;

    private final String stripePrivateKey;
    private final CartService cartService;

    public PaymentService(@Value("${STRIPE_PRIVATE_KEY}") String stripePrivateKey, CartService cartService) {
        this.stripePrivateKey = stripePrivateKey;
        this.cartService = cartService;
    }

    public PaymentIntent createPaymentIntent(String username) throws StripeException {
        Stripe.apiKey = stripePrivateKey;
        long amount = cartService.getUserCart(username).getItems().size() * DELIVERY_AMOUNT * 100L;
        var params = PaymentIntentCreateParams.builder()
                .setAmount(amount)
                .setCurrency("EUR")
                .addPaymentMethodType("card")
                .build();
        return PaymentIntent.create(params);
    }

    @Transactional
    public PaymentIntent retrievePaymentIntent(String username, String paymentIntentId) throws StripeException {
        Stripe.apiKey = stripePrivateKey;
        var intent = PaymentIntent.retrieve(paymentIntentId);
        if (intent.getStatus().equals("succeeded")) {
            // TODO Payment confirmed and succeeded so clear user cart and store in db of that payment record and perform actions on books to mark them as loaned etc...
            cartService.clearUserCart(username);
        }
        return intent;
    }
}
