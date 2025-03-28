package fr.uge.booqin.model.collection;

import fr.uge.booqin.hibernate.entity.collection.BookCollection;

import java.util.List;
import java.util.Set;

public record CollectionsForBookResponseDTO(List<CollectionForBookDTO> collections) {
    public static CollectionsForBookResponseDTO from(Set<BookCollection> collections, Long bookId) {
        return new CollectionsForBookResponseDTO(
                collections.stream()
                        .map(collection -> CollectionForBookDTO.from(collection, bookId))
                        .toList()
        );
    }
}