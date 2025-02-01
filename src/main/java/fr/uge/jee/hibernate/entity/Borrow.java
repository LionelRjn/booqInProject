package fr.uge.jee.hibernate.entity;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
public class Borrow {
    public enum BorrowStatus {
        LOANABLE, SHIPPING, LOANED, RETURNED_OR_NEED_TO_BE_RETURNED
    }

    @Id
    @GeneratedValue
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lender_id")
    private User lender;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "borrower_id")
    private User borrower;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id")
    private Book book;
    
    private BorrowStatus status;
    private LocalDateTime startDate;
    private LocalDateTime endDate;


    public Borrow() {

    }

    public Borrow(User lender, User borrower, Book book, LocalDateTime startDate, LocalDateTime endDate) {
        this.lender = lender;
        this.borrower = borrower;
        this.book = book;
        this.status = BorrowStatus.LOANABLE;
        this.startDate = startDate;
        this.endDate = endDate;
    }
}