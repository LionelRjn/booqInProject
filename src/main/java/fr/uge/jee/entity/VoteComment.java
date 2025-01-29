package fr.uge.jee.entity;

import javax.persistence.*;

@Entity
public class VoteComment implements Vote<Comment> {
    @Id
    @GeneratedValue
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn
    private Comment target;

    private int voteType; // 1 = upvote, -1 = downvote

    @Override
    public Long getId() { return id; }

    @Override
    public User getUser() { return user; }

    @Override
    public Comment getTarget() { return target; }

    @Override
    public int getVoteType() { return voteType; }
}
