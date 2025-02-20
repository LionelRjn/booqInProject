package fr.uge.booqin.model.book;

import fr.uge.booqin.hibernate.entity.book.Author;

public record AuthorDetailsDTO(Long id, String name) {

    public static AuthorDetailsDTO from(Author author) {
        return new AuthorDetailsDTO(author.getId(), author.getName());
    }
}
