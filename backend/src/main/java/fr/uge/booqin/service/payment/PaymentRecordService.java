package fr.uge.booqin.service.payment;

import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.model.Refund;
import com.stripe.param.PaymentIntentCreateParams;
import com.stripe.param.RefundCreateParams;
import fr.uge.booqin.hibernate.entity.book.PaymentType;
import fr.uge.booqin.hibernate.entity.cart.PaymentRecord;
import fr.uge.booqin.repository.cart.PaymentRecordRepository;
import fr.uge.booqin.repository.user.UserRepository;
import fr.uge.booqin.service.cart.CartService;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Objects;

/// <summary>
/// The `PaymentRecordService` class is responsible for managing payment records in the system.
/// </summary>
@Service
@AllArgsConstructor
public class PaymentRecordService {
    private final PaymentRecordRepository paymentRecordRepository;
    private final UserRepository userRepository;

    /// <summary>
    /// Creates and stores a new payment record in the system.
    /// </summary>
    /// <param name="amount">The payment amount in smallest currency unit (e.g. cents).</param>
    /// <param name="currency">The currency code (e.g. "EUR"). Must not be null.</param>
    /// <param name="transactionId">The unique transaction ID from the payment provider. Must not be null.</param>
    /// <exception cref="UsernameNotFoundException">Thrown if no user is found with the provided username.</exception>
    @Transactional
    public void create(String username, Long amount, String currency, PaymentType paymentType, String transactionId, PaymentRecord.PaymentStatus paymentStatus) {
        Objects.requireNonNull(username);
        Objects.requireNonNull(amount);
        Objects.requireNonNull(currency);
        Objects.requireNonNull(paymentType);
        Objects.requireNonNull(transactionId);
        Objects.requireNonNull(paymentStatus);
        var user = userRepository.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException("User" + username+ " not found"));
        var record = new PaymentRecord(user, amount, currency, paymentType, transactionId, paymentStatus);
        paymentRecordRepository.save(record);
    }
}