package fr.uge.booqin.model.collection;

import fr.uge.booqin.hibernate.entity.collection.BookCollection;

public record CollectionForBookDTO(Long id, String title, boolean containsBook) {
    public static CollectionForBookDTO from(BookCollection collection, Long bookId) {
        return new CollectionForBookDTO(
                collection.getId(),
                collection.getTitle(),
                collection.containsBookWithId(bookId)
        );
    }
}