package fr.uge.booqin.hibernate.entity.cart;

import com.stripe.model.PaymentMethod;
import fr.uge.booqin.hibernate.entity.book.Loan;
import fr.uge.booqin.hibernate.entity.book.LoanableBook;
import fr.uge.booqin.hibernate.entity.book.PaymentType;
import fr.uge.booqin.hibernate.entity.user.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "PaymentRecords")
@Getter
@Setter
@NoArgsConstructor
public class PaymentRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private Long amount;

    @Column(nullable = false)
    private String currency;

    @Column(nullable = false)
    private LocalDateTime paymentDate;

    @Enumerated(EnumType.STRING)
    private PaymentStatus status;

    @Column(unique = true)
    private String transactionId;

    @Column(nullable = false)
    private PaymentType paymentType;

    public PaymentRecord(User user, Long amount, String currency, PaymentType paymentType, String transactionId, PaymentStatus status) {
        this.user = user;
        this.amount = amount;
        this.currency = currency;
        this.paymentType = paymentType;
        this.transactionId = transactionId;
        this.status = status;
        this.paymentDate = LocalDateTime.now();
    }

    public enum PaymentStatus {
        COMPLETED, REFUNDED
    }
}
