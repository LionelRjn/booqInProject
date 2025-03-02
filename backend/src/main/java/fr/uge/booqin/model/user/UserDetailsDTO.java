package fr.uge.booqin.model.user;

import com.fasterxml.jackson.annotation.JsonIgnore;
import fr.uge.booqin.hibernate.entity.user.User;

public record UserDetailsDTO(Long id, String username, String firstname, String lastname, String email,
                             @JsonIgnore
                             String password) {
    public static UserDetailsDTO from(User user) {
        return new UserDetailsDTO(user.getId(), user.getUsername(), user.getFirstname(), user.getLastname(), user.getEmail(), user.getPassword());
    }
}