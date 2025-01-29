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

    public Follow() {

    }

    public Follow(User follower, User followedUser, Book followedBook, Collection followedCollection) {
        this.follower = follower;
        this.followedUser = followedUser;
        this.followedBook = followedBook;
        this.followedCollection = followedCollection;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getFollower() {
        return follower;
    }

    public void setFollower(User follower) {
        this.follower = follower;
    }

    public User getFollowedUser() {
        return followedUser;
    }

    public void setFollowedUser(User followedUser) {
        this.followedUser = followedUser;
    }

    public Book getFollowedBook() {
        return followedBook;
    }

    public void setFollowedBook(Book followedBook) {
        this.followedBook = followedBook;
    }

    public Collection getFollowedCollection() {
        return followedCollection;
    }

    public void setFollowedCollection(Collection followedCollection) {
        this.followedCollection = followedCollection;
    }

}