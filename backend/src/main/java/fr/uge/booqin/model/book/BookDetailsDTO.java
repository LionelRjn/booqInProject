package fr.uge.booqin.model.book;

import fr.uge.booqin.hibernate.entity.book.Book;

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
        int upVotes,
        int downVotes,
        String cover,
        Set<CategoryDetailsDTO> categories,
        int availableCopies,
        boolean registeredWaitingList) {

    public static BookDetailsDTO from(Book book, int availableCopies, boolean registeredWaitingList) {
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
                book.getUpVotes(),
                book.getDownVotes(),
                cover ,
                book.getCategories().stream().map(CategoryDetailsDTO::from).collect(Collectors.toSet()),
                availableCopies,
                registeredWaitingList
        );
    }
}
