package fr.uge.booqin.model.user;

import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.book.Loan;

import java.time.LocalDateTime;

public record BookBorrowingResponseDTO(Long id, String title, String isbn10, String isbn13, String authorName,
                                       String cover) {
    public static BookBorrowingResponseDTO from(Book book) {
        return new BookBorrowingResponseDTO(book.getId(), book.getTitle(), book.getIsbn10(), book.getIsbn13(), book.getAuthor().getName(), book.getCoverImageAsBase64());
    }
}
