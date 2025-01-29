package fr.uge.jee.entity;

import java.io.Serializable;

public class VoteId implements Serializable {
    private User user;
    private Long targetId; // on remplace le 'T' par un Long

    public VoteId() {
    }

    public VoteId(User user, Long targetId) {
        this.user = user;
        this.targetId = targetId;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Long getTargetId() {
        return targetId;
    }

    public void setTargetId(Long targetId) {
        this.targetId = targetId;
    }
}
