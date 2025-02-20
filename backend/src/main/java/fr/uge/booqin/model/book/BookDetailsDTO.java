package fr.uge.booqin.model.book;

import fr.uge.booqin.hibernate.entity.book.Book;

import java.util.Set;
import java.util.stream.Collectors;

public record BookDetailsDTO(Long id, AuthorDetailsDTO author, String title,
                             String description,
                             String isbn, String publisher,
                             int publishedYear, int pagesCount,
                             byte[] cover, Set<CategoryDetailsDTO> categories) {

    public static BookDetailsDTO from(Book book) {
        return new BookDetailsDTO(book.getId(), AuthorDetailsDTO.from(book.getAuthor()), book.getTitle(), book.getDescription(), book.getIsbn(), book.getPublisher(),
                book.getPublishedYear(), book.getPagesCount(), book.getCover(), book.getCategories().stream().map(CategoryDetailsDTO::from).collect(Collectors.toSet()));
    }
}
