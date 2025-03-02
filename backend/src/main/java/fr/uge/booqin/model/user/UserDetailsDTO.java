package fr.uge.booqin.model.user;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import fr.uge.booqin.hibernate.entity.user.User;

public record UserDetailsDTO(Long id, String username, String firstname, String lastname, String email,
                             @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
                             String password) {
    public static UserDetailsDTO from(User user) {
        return new UserDetailsDTO(user.getId(), user.getUsername(), user.getFirstname(), user.getLastname(), user.getEmail(), user.getPassword());
    }
}