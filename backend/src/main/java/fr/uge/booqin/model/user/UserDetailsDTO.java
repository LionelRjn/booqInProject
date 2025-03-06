package fr.uge.booqin.model.user;

import fr.uge.booqin.hibernate.entity.follow.UserFollow;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import fr.uge.booqin.hibernate.entity.user.User;

import java.util.List;

public record UserDetailsDTO(Long id, String username, String firstname, String lastname, String email, String password, List<UserFollow> followingUser) {
public record UserDetailsDTO(Long id, String username, String firstname, String lastname, String email,
                             @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
                             String password) {
    public static UserDetailsDTO from(User user) {
        if (user == null) {
            throw new IllegalStateException("User should not be null");
        }

        System.out.println("DTO USER : " + user.getClass().getName()); // Vérifie si c'est un proxy

        return new UserDetailsDTO(
                user.getId(),
                user.getUsername(),  // Problème ici si `user` est un proxy non initialisé
                user.getFirstname(),
                user.getLastname(),
                user.getEmail(),
                user.getPassword(),
                user.getFollowingUsers()
        );
    }

}