package fr.uge.jee.entity;
import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
public class Borrow {
    @Id
    @GeneratedValue
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn
    private User lender;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn
    private User borrower;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn
    private Book book;
    
    private String status; // 'pending', 'approved', 'rejected', 'returned'
    private LocalDateTime startDate;
    private LocalDateTime endDate;
}