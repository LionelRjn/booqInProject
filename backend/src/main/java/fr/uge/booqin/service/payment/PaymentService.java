package fr.uge.booqin.service.payment;

import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.param.PaymentIntentCreateParams;
import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.model.search.Search;
import fr.uge.booqin.repository.collection.CollectionRepository;
import fr.uge.booqin.service.book.BookService;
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

    private final String stripePrivateKey;

    public PaymentService(@Value("${STRIPE_PRIVATE_KEY}") String stripePrivateKey) {
        this.stripePrivateKey = stripePrivateKey;
    }

    public PaymentIntent createPaymentIntent() throws StripeException {
        Stripe.apiKey = stripePrivateKey;
        var params = PaymentIntentCreateParams.builder()
                .setAmount(50L) // TODO Probably add Auth user to method so you can retrieve user Shopping Cart and with that compute the actual Amount user has to pay
                .setCurrency("EUR")
                .addPaymentMethodType("card")
                .build();
        return PaymentIntent.create(params);
    }

    public PaymentIntent retrievePaymentIntent(String paymentIntentId) throws StripeException {
        Stripe.apiKey = stripePrivateKey;
        return PaymentIntent.retrieve(paymentIntentId);
    }
}
