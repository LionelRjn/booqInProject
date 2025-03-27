package fr.uge.booqin.service.payment;

import fr.uge.booqin.hibernate.entity.book.PaymentType;
import fr.uge.booqin.hibernate.entity.cart.PaymentRecord;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.repository.cart.PaymentRecordRepository;
import fr.uge.booqin.repository.user.UserRepository;
import fr.uge.booqin.utils.MockUserUtils;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class PaymentRecordTest {

    @MockitoBean
    private PaymentRecordRepository paymentRecordRepository;

    @MockitoBean
    private UserRepository userRepository;

    @Autowired
    private PaymentRecordService paymentRecordService;

    @Test
    void testCreatePaymentRecord_Success() {
        String username = "testuser";
        Long amount = 1000L;
        String currency = "EUR";
        PaymentType paymentType = PaymentType.CREDIT_CARD;
        String transactionId = "txn_123";
        PaymentRecord.PaymentStatus paymentStatus = PaymentRecord.PaymentStatus.COMPLETED;

        User user = MockUserUtils.withUsername(username);

        when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));

        paymentRecordService.create(username, amount, currency, paymentType, transactionId, paymentStatus);

        verify(userRepository, times(1)).findByUsername(username);
        verify(paymentRecordRepository, times(1)).save(any(PaymentRecord.class));
    }

    @Test
    void testCreatePaymentRecord_UserNotFound() {
        String username = "nonexistent";
        when(userRepository.findByUsername(username)).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class, () ->
                paymentRecordService.create(username, 1000L, "EUR", PaymentType.CREDIT_CARD, "txn_123", PaymentRecord.PaymentStatus.COMPLETED)
        );
        verify(userRepository, times(1)).findByUsername(username);
        verify(paymentRecordRepository, never()).save(any());
    }

    @Test
    void testCreatePaymentRecord_NullParameters() {
        User user = new User();
        user.setUsername("testuser");
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));

        assertThrows(NullPointerException.class, () ->
                paymentRecordService.create("testuser", null, "EUR", PaymentType.CREDIT_CARD, "txn_123", PaymentRecord.PaymentStatus.COMPLETED)
        );
        assertThrows(NullPointerException.class, () ->
                paymentRecordService.create("testuser", 1000L, null, PaymentType.CREDIT_CARD, "txn_123", PaymentRecord.PaymentStatus.COMPLETED)
        );
        assertThrows(NullPointerException.class, () ->
                paymentRecordService.create("testuser", 1000L, "EUR", null, "txn_123", PaymentRecord.PaymentStatus.COMPLETED)
        );
        assertThrows(NullPointerException.class, () ->
                paymentRecordService.create("testuser", 1000L, "EUR", PaymentType.CREDIT_CARD, null, PaymentRecord.PaymentStatus.COMPLETED)
        );
        assertThrows(NullPointerException.class, () ->
                paymentRecordService.create("testuser", 1000L, "EUR", PaymentType.CREDIT_CARD, "txn_123", null)
        );
    }
}