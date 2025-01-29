package fr.uge.jee.entity;
import javax.persistence.*;
import java.util.List;

@Entity
public class Cart {
    @Id
    @GeneratedValue
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn
    private User user;
    
    private String status; // 'open', 'completed'
    private String paymentType;
    
    @ManyToMany
    private List<Book> books;
}
