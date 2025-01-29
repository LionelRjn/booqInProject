package fr.uge.jee.entity;
import javax.persistence.*;
import java.time.LocalDate;
import java.util.List;

@Entity
public class Collection {
    @Id
    @GeneratedValue
    private Long id;
    private String name;
    private boolean visibility; // true = public, false = private
    private String description;
    private LocalDate createdAt;
    private LocalDate lastUpdated;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn
    private User user;
    
    @ManyToMany
    private List<Book> books;
}