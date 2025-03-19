package fr.uge.booqin.hibernate.entity.book;

import fr.uge.booqin.hibernate.entity.user.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "Loans")
@Getter
@Setter
@NoArgsConstructor
public class Loan {
    private static final int MAX_LOAN_WEEK = 4;

    public enum PaymentType {
        CREDIT_CARD
    }

    @Id
    @GeneratedValue
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id")
    private User owner;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "borrower_id")
    private User borrower;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id")
    private LoanableBook loanableBook;

    private PaymentType paymentType;
    private LocalDateTime startDate;
    private LocalDateTime endDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipping_label_id")
    private ShippingLabel shippingLabel;

    public Loan(User owner, User borrower, LoanableBook loanableBook, PaymentType paymentType, ShippingLabel shippingLabel) {
        this.owner = Objects.requireNonNull(owner);
        this.borrower = Objects.requireNonNull(borrower);
        this.loanableBook = Objects.requireNonNull(loanableBook);
        this.paymentType = Objects.requireNonNull(paymentType);
        this.startDate = LocalDateTime.now();
        this.endDate = startDate.plusWeeks(MAX_LOAN_WEEK);
        this.shippingLabel = shippingLabel;
    }
}