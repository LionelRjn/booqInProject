package fr.uge.booqin.model.collection;

import fr.uge.booqin.hibernate.entity.collection.BookCollection;

public record CollectionDetailsInMyCollectionsDTO(
        Long id,
        String title,
        boolean visible,
        String description
) {
    public static CollectionDetailsInMyCollectionsDTO from(BookCollection collection) {
        return new CollectionDetailsInMyCollectionsDTO(
                collection.getId(),
                collection.getTitle(),
                collection.isVisible(),
                collection.getDescription()
        );
    }
}