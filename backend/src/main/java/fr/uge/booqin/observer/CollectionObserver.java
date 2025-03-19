package fr.uge.booqin.observer;

public interface CollectionObserver {
    void onBookAddedToCollection(Long collectionId, Long bookId, Long userId);
    void onCollectionUpdated(Long collectionId, Long userId);
    void onCollectionDeleted(Long collectionId, Long userId);
    void onCollectionCreated(Long collectionId, Long userId);
}