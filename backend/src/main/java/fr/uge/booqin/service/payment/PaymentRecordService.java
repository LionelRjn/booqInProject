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

@Service
@AllArgsConstructor
public class PaymentRecordService {
    private final PaymentRecordRepository paymentRecordRepository;
    private final UserRepository userRepository;

    @Transactional
    public void create(String username, Long amount, String currency, PaymentType paymentType, String transactionId, PaymentRecord.PaymentStatus paymentStatus) {
        var user = userRepository.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException("User" + username+ " not found"));
        var record = new PaymentRecord(user, amount, currency, paymentType, transactionId, paymentStatus);
        paymentRecordRepository.save(record);
    }
}
