package fr.uge.booqin.service.payment;

import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.model.Refund;
import com.stripe.param.PaymentIntentCreateParams;
import com.stripe.param.RefundCreateParams;
import fr.uge.booqin.hibernate.entity.book.LoanableBook;
import fr.uge.booqin.observer.CartNotificationObserver;
import fr.uge.booqin.observer.CollectionNotificationObserver;
import fr.uge.booqin.service.cart.CartService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
public class PaymentService {
    private static final int DELIVERY_AMOUNT = 6;

    private final String stripePrivateKey;
    private final CartService cartService;
    private final CartNotificationObserver cartNotificationObserver;

    public PaymentService(@Value("${STRIPE_PRIVATE_KEY}") String stripePrivateKey, CartService cartService, CartNotificationObserver notificationObserver) {
        this.stripePrivateKey = stripePrivateKey;
        this.cartService = cartService;
        this.cartNotificationObserver = notificationObserver;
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
    public boolean attemptToConfirmPayment(String username, String paymentIntentId) throws StripeException {
        var cart = cartService.getUserCart(username);

        System.out.println("item in cart " + cart.getItems().stream().map(x -> x.getBook().getTitle()).collect(Collectors.joining(", ")));
        if (!cartService.validateUserCart(username)) {
            RefundCreateParams refundCreateParams = RefundCreateParams.builder().setPaymentIntent(paymentIntentId).build();
            Refund.create(refundCreateParams);
            return false;
        }
        System.out.println("item in cart " + cart.getItems().stream().map(x -> x.getBook().getTitle()).collect(Collectors.joining(", ")));
        var bookIds = cart.getItems().stream()
                .map(loan -> loan.getBook().getId())
                .collect(Collectors.toSet());
        cartNotificationObserver.onBooksRented(username, bookIds);
        System.out.println("payement succcccccccceeeeeeeeeeeeesssss");
        // TODO Cart validation succeeded => store in db that payment record
        System.err.println("Payment confirmation successful");
        return true;
    }
}
