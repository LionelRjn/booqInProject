package fr.uge.booqin.model.collection;

import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.model.user.UserDetailsDTO;


public record CollectionDTO(
        Long id,
        String title,
        boolean visible,
        String owner
) {
    public static CollectionDTO from(BookCollection bookCollection) {
        return new CollectionDTO(
                bookCollection.getId(),
                bookCollection.getTitle(),
                bookCollection.isVisible(),
                bookCollection.getUser() != null ? bookCollection.getUser().getUsername() : null
        );
    }
}