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
import fr.uge.booqin.service.payment.PaymentService;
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

import java.security.Principal;

/// <summary>
/// The `PaymentController` class is a Spring MVC controller responsible for handling payment-related requests.
/// </summary>
@Controller
public class PaymentController {
    private final String stripePublicKey;
    private final String stripePrivateKey;
    private final PaymentService paymentService;


    public PaymentController(@Value("${STRIPE_PUBLIC_KEY}") String stripePublicKey, @Value("${STRIPE_PRIVATE_KEY}") String stripePrivateKey, PaymentService paymentService) {
        this.stripePublicKey = stripePublicKey;
        this.stripePrivateKey = stripePrivateKey;
        this.paymentService = paymentService;
    }

    /// <summary>
    /// Handles GET requests to the `/payment-form` endpoint.
    /// This method initializes a Stripe PaymentIntent and prepares the payment form for display.
    /// </summary>
    /// <returns>
    /// The view "payment/payment-form" with the necessary Stripe client secret and public key.
    /// </returns>
    @GetMapping("/payment-form")
    public String getPaymentForm( Model model, Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }
        try {
            var intent = paymentService.createPaymentIntent(principal.getName());
            model.addAttribute("client_secret", intent.getClientSecret());
            model.addAttribute("stripe_public_key", stripePublicKey);
        } catch (StripeException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return "payment/payment-form";
    }

    /// <summary>
    /// Handles GET requests to the `/payment-status` endpoint.
    /// This method retrieves the status of a payment intent from Stripe and displays the payment status.
    /// </summary>
    /// <param name="paymentIntentId">The ID of the payment intent to retrieve.</param>
    /// <param name="clientSecret">The client secret associated with the payment intent.</param>
    /// <returns>
    /// The view "payment/payment-status" with the payment success or failure status.
    /// </returns>
    /// <exception cref="ResponseStatusException">
    /// Thrown with status `HttpStatus.NOT_FOUND` if the payment intent is not found.
    /// </exception>
    @GetMapping("/payment-status")
    public String getPaymentStatus(@RequestParam(name = "payment_intent") String paymentIntentId,
                                   @RequestParam(name = "payment_intent_client_secret") String clientSecret, Model model, Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }
        Stripe.apiKey = stripePrivateKey;
        PaymentIntent paymentIntent = null;
        try {
            paymentIntent = paymentService.retrievePaymentIntent(principal.getName(), paymentIntentId);

        } catch (StripeException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
        if (paymentIntent == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment not found");
        }
        if (paymentIntent.getStatus().equals("succeeded")) {
            model.addAttribute("success", true);
        } else {
            model.addAttribute("success", false);
        }
        return "payment/payment-status";
    }
}
