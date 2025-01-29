package fr.uge.jee.entity;

import javax.persistence.*;

@MappedSuperclass
@IdClass(VoteId.class)
abstract class AbtractVote {

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    private User user;

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    private Long targetId;

    private int voteType; // 1 = upvote, -1 = downvote

    public void setUser(User user) {
        this.user = user;
    }

    public void setTarget(Long targetId) {
        this.targetId = targetId;
    }

    public int getVoteType() {
        return voteType;
    }

    public void setVoteType(int voteType) {
        this.voteType = voteType;
    }

    public User getUser() { return user; }

    public Long getTarget() { return targetId; }
}
