package fr.uge.jee.entity;

import javax.persistence.*;

@Entity
public class VoteCollection implements Vote<Collection> {
    @Id
    @GeneratedValue
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn
    private Collection target;

    private int voteType; // 1 = upvote, -1 = downvote

    @Override
    public Long getId() { return id; }

    @Override
    public User getUser() { return user; }

    @Override
    public Collection getTarget() { return target; }

    @Override
    public int getVoteType() { return voteType; }
}
