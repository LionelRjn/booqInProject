package fr.uge.booqin.model.search;

import fr.uge.booqin.hibernate.entity.book.Book;

public record BookSearchDTO(Long id, String title, String isbn10, String isbn13, String cover) {

    public static BookSearchDTO from(Book book) {
        return new BookSearchDTO(book.getId(), book.getTitle(), book.getIsbn10(), book.getIsbn13(), book.getCoverImageAsBase64());
    }
}
