package fr.uge.jee.hibernate.entity.vote;

import java.io.Serializable;
import java.util.Objects;

public class VoteKey implements Serializable {

    private Long user;
    private Long entity;

    public VoteKey() {}

    public VoteKey(Long userId, Long entityId) {
        this.user = userId;
        this.entity = entityId;
    }
}
