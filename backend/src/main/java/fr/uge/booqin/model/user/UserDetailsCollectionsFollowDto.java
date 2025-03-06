package fr.uge.booqin.model.user;

import fr.uge.booqin.hibernate.entity.follow.CollectionFollow;
import fr.uge.booqin.hibernate.entity.user.User;

import java.util.List;

public record UserDetailsCollectionsFollowDto(Long id, String username, String firstname, String lastname, String email, String password, List<CollectionFollow> bookCollections) {
    public static UserDetailsCollectionsFollowDto from(User user) {
        if (user == null) {
            throw new IllegalStateException("User should not be null");
        }

        System.out.println("DTO USER : " + user.getClass().getName()); // Vérifie si c'est un proxy

        return new UserDetailsCollectionsFollowDto(
                user.getId(),
                user.getUsername(),
                user.getFirstname(),
                user.getLastname(),
                user.getEmail(),
                user.getPassword(),
                user.getFollowingCollections()
        );
    }

}

