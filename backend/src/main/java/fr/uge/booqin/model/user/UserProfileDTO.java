package fr.uge.booqin.model.user;

import com.fasterxml.jackson.annotation.JsonProperty;
import fr.uge.booqin.hibernate.entity.follow.UserFollow;
import fr.uge.booqin.hibernate.entity.user.Address;
import fr.uge.booqin.hibernate.entity.user.User;

import java.util.List;

public record UserProfileDTO(Long id, String username, String firstname, String lastname, String email, Address address) {

    public static UserProfileDTO from(User user) {
        if (user == null) {
            throw new IllegalStateException("User should not be null");
        }

        System.out.println("DTO USER : " + user.getClass().getName()); // Vérifie si c'est un proxy

        return new UserProfileDTO(
                user.getId(),
                user.getUsername(),  // Problème ici si `user` est un proxy non initialisé
                user.getFirstname(),
                user.getLastname(),
                user.getEmail(),
                user.getAddress()
        );
    }



}