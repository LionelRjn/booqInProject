package fr.uge.booqin.model.search;

import fr.uge.booqin.hibernate.entity.collection.BookCollection;

public record BookCollectionSearchDTO(Long id, String title) {
    public static BookCollectionSearchDTO from(BookCollection bookCollection) {
        return new BookCollectionSearchDTO(bookCollection.getId(), bookCollection.getTitle());
    }
}
