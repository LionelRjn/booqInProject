package fr.uge.jee.entity;
import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
public class Borrow {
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
    @JoinColumn
    private Book book;
    
    private String status; // 'pending', 'approved', 'rejected', 'returned'
    private LocalDateTime startDate;
    private LocalDateTime endDate;

    public User getBorrower() {
        return borrower;
    }

    public void setBorrower(User borrower) {
        this.borrower = borrower;
    }

    public User getLender() {
        return lender;
    }

    public void setLender(User lender) {
        this.lender = lender;
    }
}