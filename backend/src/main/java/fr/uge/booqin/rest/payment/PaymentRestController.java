package fr.uge.booqin.rest.payment;

import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import fr.uge.booqin.hibernate.entity.book.PaymentType;
import fr.uge.booqin.hibernate.entity.cart.PaymentRecord;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.service.payment.PaymentRecordService;
import fr.uge.booqin.service.payment.PaymentService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;

@RestController
@AllArgsConstructor
@RequestMapping("/api/v1")
public class PaymentRestController {

    private final PaymentService paymentService;
    private final PaymentRecordService paymentRecordService;

    public record PaymentCreation(String clientSecret) {}

    @GetMapping("/create-intent")
    public PaymentCreation createIntent(Principal principal) {
        if (principal == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Unauthorized");
        }
        try {
            return new PaymentCreation( paymentService.createPaymentIntent(principal.getName()).getClientSecret());
        } catch (StripeException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @PostMapping("confirm-intent/{id}")
    public void confirmPayment(Principal principal, @PathVariable(name = "id") String paymentIntentId) {
        if (principal == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Unauthorized");
        }
        try {
            var intent = PaymentIntent.retrieve(paymentIntentId);
            if (intent == null || !intent.getStatus().equals("succeeded")) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Payment confirmation failed");
            }
            var paymentConfirmationSuccess = paymentService.attemptToConfirmPayment(principal.getName(), paymentIntentId);
            paymentRecordService.create(principal.getName(), intent.getAmount(), intent.getCurrency(),
                    PaymentType.CREDIT_CARD, intent.getId(), paymentConfirmationSuccess ? PaymentRecord.PaymentStatus.COMPLETED: PaymentRecord.PaymentStatus.REFUNDED);
            if (!paymentConfirmationSuccess) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Payment confirmation failed");
            }
        } catch (StripeException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }
}
