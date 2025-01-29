package fr.uge.jee.entity;
import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
public class Waiting {
    @Id
    @GeneratedValue
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn
    private Book book;
    
    private LocalDateTime date;
}