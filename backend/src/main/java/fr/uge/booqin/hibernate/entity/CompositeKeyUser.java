package fr.uge.booqin.hibernate.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
public class CompositeKeyUser implements Serializable {
    private Long user;
    private Long entity;

    public CompositeKeyUser(Long userId, Long entityId) {
        this.user = Objects.requireNonNull(userId);
        this.entity = Objects.requireNonNull(entityId);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof CompositeKeyUser other)) {
            return false;
        }
        if (user == null || other.user == null) {
            return false;
        }
        return user.equals(other.user) && entity.equals(other.entity);
    }

    @Override
    public int hashCode() {
        return user != null && entity != null ? Objects.hash(user, entity) : super.hashCode();
    }
}
