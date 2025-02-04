package fr.uge.booqin.hibernate.entity;

import java.io.Serializable;

public class CompositeKeyUser implements Serializable {

    private Long user;
    private Long entity;

    public CompositeKeyUser() {

    }

    public CompositeKeyUser(Long userId, Long entityId) {
        this.user = userId;
        this.entity = entityId;
    }
}
