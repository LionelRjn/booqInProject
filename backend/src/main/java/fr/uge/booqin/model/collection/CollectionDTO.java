package fr.uge.booqin.model.collection;

import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.model.book.BookDetailsDTO;
import fr.uge.booqin.model.user.UserDetailsDTO;

import java.util.Set;
import java.util.stream.Collectors;

public record CollectionDTO(
        Long id,
        String title,
        String description,
        boolean visible,
        UserDetailsDTO owner,
        Set<BookDetailsDTO> books
) {
    public static CollectionDTO from(BookCollection bookCollection) {
        return new CollectionDTO(
                bookCollection.getId(),
                bookCollection.getTitle(),
                bookCollection.getDescription(),
                bookCollection.isVisible(),
                UserDetailsDTO.from(bookCollection.getUser()),
                bookCollection.getBooks().stream()
                        .map(BookDetailsDTO::from)
                        .collect(Collectors.toSet())
        );
    }
}