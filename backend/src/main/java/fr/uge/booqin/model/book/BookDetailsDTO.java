package fr.uge.booqin.model.book;

import fr.uge.booqin.hibernate.entity.book.Book;

import java.util.Base64;
import java.util.Set;
import java.util.stream.Collectors;

public record BookDetailsDTO(
        Long id,
        AuthorDetailsDTO author,
        String title,
        String description,
        String isbn,
        String publisher,
        int publishedYear,
        int pagesCount,
        String cover,
        Set<CategoryDetailsDTO> categories, int loanableBooksQuantity) {

    public static BookDetailsDTO from(Book book) {
        var cover = book.getCover() != null ? "data:image/jpg;base64," + Base64.getEncoder().encodeToString(book.getCover()) : null;
        return new BookDetailsDTO(
                book.getId(),
                AuthorDetailsDTO.from(book.getAuthor()),
                book.getTitle(),
                book.getDescription(),
                book.getIsbn(),
                book.getPublisher(),
                book.getPublishedYear(),
                book.getPagesCount(), cover ,
                book.getCategories().stream().map(CategoryDetailsDTO::from).collect(Collectors.toSet()),
                book.getLoanableBooks().size()
        );
    }
}
