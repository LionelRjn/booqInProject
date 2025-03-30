package fr.uge.booqin.model.collection;

import fr.uge.booqin.hibernate.entity.collection.BookCollection;

import java.util.List;

public record MyCollectionsResponseDTO(
        List<CollectionDetailsInMyCollectionsDTO> userFollowedCollections,
        List<CollectionDetailsInMyCollectionsDTO> collections,
        CollectionDetailsInMyCollectionsDTO likedCollection
) {
    public static MyCollectionsResponseDTO from(
            List<BookCollection> userFollowedCollections,
            List<BookCollection> collections,
            BookCollection likedCollection
    ) {
        return new MyCollectionsResponseDTO(
                userFollowedCollections.stream().map(c -> CollectionDetailsInMyCollectionsDTO.fromFollowedUsersCollections(c, c.getUser().getId())).toList(),
                collections.stream().map(CollectionDetailsInMyCollectionsDTO::from).toList(),
                likedCollection != null ? CollectionDetailsInMyCollectionsDTO.from(likedCollection) : null
        );
    }
}