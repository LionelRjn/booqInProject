package fr.uge.booqin.model.cart;

import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.book.LoanableBook;
import fr.uge.booqin.model.book.AuthorDetailsDTO;
import fr.uge.booqin.model.book.CategoryDetailsDTO;

import java.util.Base64;
import java.util.Set;
import java.util.stream.Collectors;

public record CartBookDetailsDTO(
        Long id,
        String title,
        String cover) {

    public static CartBookDetailsDTO from(LoanableBook book) {
        var cover = book.getBook().getCover() != null ? "data:image/jpg;base64," + Base64.getEncoder().encodeToString(book.getBook().getCover()) : null;
        return new CartBookDetailsDTO(
                book.getId(),
                book.getBook().getTitle(),
                cover
        );
    }
}
