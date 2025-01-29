package fr.uge.jee.entity;
import javax.persistence.*;
@Entity
public class Follow {
    @Id
    @GeneratedValue
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn
    private User follower;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn
    private User followedUser;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn
    private Book followedBook;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn
    private Collection followedCollection;
}