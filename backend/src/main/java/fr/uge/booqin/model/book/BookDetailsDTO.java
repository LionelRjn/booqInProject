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
        String isbn10,
        String isbn13,
        String publisher,
        int publishedYear,
        int pagesCount,
        int upVoteCount,
        int downVoteCount,
        String cover,
        Set<CategoryDetailsDTO> categories, int availableCopies) {

    public static BookDetailsDTO from(Book book, int availableCopies) {
        var cover = book.getCoverImageAsBase64();
        return new BookDetailsDTO(
                book.getId(),
                AuthorDetailsDTO.from(book.getAuthor()),
                book.getTitle(),
                book.getDescription(),
                book.getIsbn10(),
                book.getIsbn13(),
                book.getPublisher(),
                book.getPublishedYear(),
                book.getPagesCount(),
                book.getUpVoteCount(),
                book.getDownVoteCount(),
                cover ,
                book.getCategories().stream().map(CategoryDetailsDTO::from).collect(Collectors.toSet()),
                availableCopies
        );
    }
}
