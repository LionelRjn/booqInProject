package fr.uge.booqin.model.search;

import fr.uge.booqin.hibernate.entity.book.Book;

public record BookSearchDTO(Long id, String title, String isbn, byte[] cover) {

    public static BookSearchDTO from(Book book) {
        return new BookSearchDTO(book.getId(), book.getTitle(), book.getIsbn(), book.getCover());
    }
}
