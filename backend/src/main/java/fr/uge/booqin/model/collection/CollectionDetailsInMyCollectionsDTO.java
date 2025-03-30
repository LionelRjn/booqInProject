package fr.uge.booqin.model.collection;

import fr.uge.booqin.hibernate.entity.collection.BookCollection;

public record CollectionDetailsInMyCollectionsDTO(
        Long id,
        String title,
        boolean visible,
        String description,
        UserDetailsInCollectionDTO user
) {
    public static CollectionDetailsInMyCollectionsDTO from(BookCollection collection) {
        return new CollectionDetailsInMyCollectionsDTO(
                collection.getId(),
                collection.getTitle(),
                collection.isVisible(),
                collection.getDescription(),
                collection.getUser() != null
                        ? new UserDetailsInCollectionDTO(collection.getUser().getId(), collection.getUser().getUsername())
                        : null
        );
    }

    public static CollectionDetailsInMyCollectionsDTO fromFollowedUsersCollections(BookCollection collection, Long userId) {
        return new CollectionDetailsInMyCollectionsDTO(
                userId,
                collection.getTitle(),
                collection.isVisible(),
                collection.getDescription(),
                collection.getUser() != null
                        ? new UserDetailsInCollectionDTO(collection.getUser().getId(), collection.getUser().getUsername())
                        : null
        );
    }
}