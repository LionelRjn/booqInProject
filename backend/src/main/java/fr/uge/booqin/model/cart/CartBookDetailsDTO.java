package fr.uge.booqin.model.cart;

import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.model.book.AuthorDetailsDTO;
import fr.uge.booqin.model.book.CategoryDetailsDTO;

import java.util.Base64;
import java.util.Set;
import java.util.stream.Collectors;

public record CartBookDetailsDTO(
        Long id,
        String title,
        String cover) {

    public static CartBookDetailsDTO from(Book book) {
        var cover = book.getCover() != null ? "data:image/jpg;base64," + Base64.getEncoder().encodeToString(book.getCover()) : null;
        return new CartBookDetailsDTO(
                book.getId(),
                book.getTitle(),
                cover
        );
    }
}
