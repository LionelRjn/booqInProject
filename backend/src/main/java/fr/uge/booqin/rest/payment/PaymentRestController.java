package fr.uge.booqin.rest.payment;

import com.stripe.exception.StripeException;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.model.collection.BookCollectionCreationResultDTO;
import fr.uge.booqin.model.collection.SmartCollectionCriteria;
import fr.uge.booqin.service.payment.PaymentService;
import fr.uge.booqin.service.user.EmptySearchException;
import fr.uge.booqin.service.user.UserService;
import jakarta.validation.Valid;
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
}
