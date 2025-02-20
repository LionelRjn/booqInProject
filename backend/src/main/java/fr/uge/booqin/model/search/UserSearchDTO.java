package fr.uge.booqin.model.search;

import fr.uge.booqin.hibernate.entity.user.User;

public record UserSearchDTO(Long id, String username) {
    public static UserSearchDTO from(User user) {
        return new UserSearchDTO(user.getId(), user.getUsername());
    }
}
