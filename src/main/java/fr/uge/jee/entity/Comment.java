package fr.uge.jee.entity;
import javax.persistence.*;
import java.time.LocalDate;
import java.util.List;

@Entity
public class Comment {
    @Id
    @GeneratedValue
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn
    private User user;
    
    private String content;
    private LocalDate createdAt;
    
    @OneToMany(mappedBy = "parentComment", cascade = CascadeType.ALL)
    private List<Comment> replies;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn
    private Comment parentComment;
}