package fr.uge.booqin.model.collection;

import fr.uge.booqin.hibernate.entity.book.Book;

public record BookInCollectionDTO(
        Long id,
        String title,
        String coverImage
) {
    public static BookInCollectionDTO from(Book book) {
        return new BookInCollectionDTO(
                book.getId(),
                book.getTitle(),
                book.getCoverImageAsBase64()
        );
    }
}