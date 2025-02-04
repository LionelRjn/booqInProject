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

    public enum LoanStatus {
        LOANABLE, SHIPPING, LOANED, RETURNED_OR_NEED_TO_BE_RETURNED
    }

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
    private Book book;
    
    private LoanStatus status;
    private PaymentType paymentType;
    private LocalDateTime startDate;
    private LocalDateTime endDate;

    public Loan(User owner, User borrower, Book book, LocalDateTime startDate, PaymentType paymentType) {
        this.owner = Objects.requireNonNull(owner);
        this.borrower = Objects.requireNonNull(borrower);
        this.book = Objects.requireNonNull(book);
        this.status = LoanStatus.LOANABLE;
        this.paymentType = Objects.requireNonNull(paymentType);
        this.startDate = Objects.requireNonNull(startDate);
        this.endDate = startDate.plusWeeks(MAX_LOAN_WEEK);
    }
}