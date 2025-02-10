package fr.uge.booqin.hibernate.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
@NoArgsConstructor
public class CompositeKeyUser implements Serializable {

    private Long user;
    private Long entity;

    public CompositeKeyUser(Long userId, Long entityId) {
        this.user = userId;
        this.entity = entityId;
    }
}
