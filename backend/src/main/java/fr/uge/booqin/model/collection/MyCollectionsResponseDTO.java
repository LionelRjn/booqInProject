package fr.uge.booqin.model.collection;

import fr.uge.booqin.hibernate.entity.collection.BookCollection;

import java.util.List;

public record MyCollectionsResponseDTO(
            List<BookCollection> userFollowedCollection,
            List<BookCollection> collections,
            BookCollection likedCollection
) {}