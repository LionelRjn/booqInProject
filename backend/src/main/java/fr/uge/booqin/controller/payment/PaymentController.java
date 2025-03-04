package fr.uge.booqin.controller.payment;

import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.param.PaymentIntentCreateParams;
import com.stripe.param.PaymentIntentRetrieveParams;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.model.book.BorrowingRequestsDetailsDTO;
import fr.uge.booqin.model.book.BorrowingsDetailsDTO;
import fr.uge.booqin.security.JwtService;
import fr.uge.booqin.service.user.UserService;
import fr.uge.booqin.service.user.UserValidationService;
import jakarta.servlet.http.HttpSession;
import lombok.AllArgsConstructor;
import org.hibernate.cfg.Environment;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class PaymentController {
    private final String stripePublicKey;
    private final String stripePrivateKey;

    public PaymentController(@Value("${STRIPE_PUBLIC_KEY}") String stripePublicKey, @Value("${STRIPE_PRIVATE_KEY}") String stripePrivateKey) {
        this.stripePublicKey = stripePublicKey;
        this.stripePrivateKey = stripePrivateKey;
    }


    @GetMapping("/payment-form")
    public String getPaymentForm( Model model) {
        Stripe.apiKey = stripePrivateKey;
        var params = PaymentIntentCreateParams.builder()
                .setAmount(50L) // TODO Probably add Auth user to method so you can retrieve user Shopping Cart and with that compute the actual Amount user has to pay
                .setCurrency("EUR")
                .addPaymentMethodType("card")
                .build();
        try {
            var intent = PaymentIntent.create(params);
            model.addAttribute("client_secret", intent.getClientSecret());
            model.addAttribute("stripe_public_key", stripePublicKey);
        } catch (StripeException e) {
            System.out.println("Stripe Error " + e.getMessage()); // TODO better Exception handling ?
        }
        return "payment/payment-form";
    }

    @GetMapping("/payment-status")
    public String getPaymentStatus(@RequestParam(name = "payment_intent") String paymentIntentId,
                                   @RequestParam(name = "payment_intent_client_secret") String clientSecret, Model model) {
        Stripe.apiKey = stripePrivateKey;
        PaymentIntent paymentIntent = null;
        try {
            paymentIntent = PaymentIntent.retrieve(paymentIntentId);

        } catch (StripeException e) {
            System.out.println("Stripe Error " + e.getMessage()); // TODO better Exception handling ?
        }
        if (paymentIntent == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment not found");
        }
        if (paymentIntent.getStatus().equals("succeeded")) {
            System.out.println("Payment succeeded");
            model.addAttribute("success", true);
        } else {
            System.out.println("Payment failed : " + paymentIntent.getStatus());
            model.addAttribute("success", false);
        }
        return "payment/payment-status";
    }
}
