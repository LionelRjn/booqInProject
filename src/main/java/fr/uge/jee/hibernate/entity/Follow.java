package fr.uge.jee.hibernate.entity;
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
    private BookCollection followedCollection;

    public Follow() {

    }

    public Follow(User follower, User followedUser, Book followedBook, BookCollection followedCollection) {
        this.follower = follower;
        this.followedUser = followedUser;
        this.followedBook = followedBook;
        this.followedCollection = followedCollection;
    }

}