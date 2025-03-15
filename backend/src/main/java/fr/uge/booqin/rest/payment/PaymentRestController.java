package fr.uge.booqin.rest.payment;

import com.stripe.exception.StripeException;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.service.payment.PaymentService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@AllArgsConstructor
@RequestMapping("/api/v1")
public class PaymentRestController {

    private final PaymentService paymentService;

    public record PaymentCreation(String clientSecret) {}

    @GetMapping("/create-intent")
    public PaymentCreation createIntent(@AuthenticationPrincipal User user) {
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Unauthorized");
        }
        try {
            return new PaymentCreation( paymentService.createPaymentIntent(user.getUsername()).getClientSecret());
        } catch (StripeException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @ResponseStatus(code = HttpStatus.CREATED, reason = "Payment has been successfully confirmed")
    @PostMapping("confirm-intent/{id}")
    public void confirmPayment(@AuthenticationPrincipal User user, @PathVariable(name = "id") String paymentIntentId) {

        System.err.println("Intent : " + paymentIntentId);
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Unauthorized");
        }
        try {
            if (!paymentService.attemptToConfirmPayment(user.getUsername(), paymentIntentId)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Payment confirmation failed");
            }
        } catch (StripeException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }
}
