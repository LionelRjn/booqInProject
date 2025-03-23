package fr.uge.booqin.model.user;

import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.model.collection.CollectionDTO;

import java.util.List;

public record UserDetailsWithCollectionsDTO(Long id, String username, List<CollectionDTO> bookCollections) {
    public static UserDetailsWithCollectionsDTO from(User user) {
        if (user == null) {
            throw new IllegalStateException("User should not be null");
        }

        System.out.println("DTO USER : " + user.getClass().getName()); // Vérifie si c'est un proxy

        return new UserDetailsWithCollectionsDTO(
                user.getId(),
                user.getUsername(),
                user.getCollections().stream().map(CollectionDTO::from).toList()
        );
    }

}

