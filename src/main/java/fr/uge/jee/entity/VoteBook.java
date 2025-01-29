package fr.uge.jee.entity;

import javax.persistence.*;

@Entity
public class VoteBook implements Vote<Book> {
    @Id
    @GeneratedValue
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn
    private Book target;

    private int voteType; // 1 = upvote, -1 = downvote

    @Override
    public Long getId() { return id; }

    @Override
    public User getUser() { return user; }

    @Override
    public Book getTarget() { return target; }

    @Override
    public int getVoteType() { return voteType; }
}
