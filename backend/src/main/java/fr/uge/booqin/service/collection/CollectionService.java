package fr.uge.booqin.service.collection;

import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.model.search.Search;
import fr.uge.booqin.observer.CollectionNotificationObserver;
import fr.uge.booqin.repository.book.AuthorRepository;
import fr.uge.booqin.repository.collection.CollectionRepository;
import fr.uge.booqin.service.book.BookService;
import fr.uge.booqin.service.user.UserService;
import fr.uge.booqin.utils.RoleUtils;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;

import java.security.Principal;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

@AllArgsConstructor
@Service
public class CollectionService {

    private final CollectionRepository collectionRepository;
    private final BookService bookService;
    private final CollectionNotificationObserver collectionObserver;
    private final UserService userService;
    private final CollectionServiceWithFailure collectionServiceWithFailure;
    private final AuthorRepository authorRepository;

    /***
     * @param search Search
     * @return Corresponding collection of BookCollection based on the search criteria and content
     */
    public List<BookCollection> search(Search search) {
        return switch (search.criteria()) {
            case COLLECTIONS, ALL -> collectionRepository.findByTitleContainingIgnoreCaseAndVisibleTrue(search.content());
            case BOOKS, CATEGORIES, USERS, AUTHORS -> List.of();
        };
    }

    /**
     * Finds a collection by its ID.
     *
     * @param id The collection ID.
     * @return An optional containing the found collection or empty if not found.
     */
    public Optional<BookCollection> findById(Long id){
        Objects.requireNonNull(id);
        return collectionRepository.findById(id);
    }

    /**
     * Finds a collection by ID, including associated books and user information.
     *
     * @param id The collection ID.
     * @return An optional containing the found collection or empty if not found.
     */
    public Optional<BookCollection> findByIdFetchBooksAndUser(Long id){
        Objects.requireNonNull(id);
        return collectionRepository.findByIdFetchBooksAndUser(id);
    }

    /**
     * Finds all collections belonging to a user.
     *
     * @param username The username.
     * @return A set of book collections owned by the user.
     */
    public Set<BookCollection> findAllByUserUsername(String username){
        Objects.requireNonNull(username);
        return collectionRepository.findAllByUserUsername(username);
    }

    public Set<BookCollection> findAllByUserUsernameFetchBooks(String username){
        Objects.requireNonNull(username);
        return collectionRepository.findAllByUserUsernameFetchBooks(username);
    }

    /**
     * Updates a collection after an edit.
     *
     * @param collection The updated collection.
     * @return The updated collection entity.
     * @throws IllegalArgumentException if the collection does not exist.
     */
    @Transactional
    public BookCollection updateAfterEdit(BookCollection collection){
        Objects.requireNonNull(collection);
        var existingCollection = findById(collection.getId())
                .orElseThrow(() -> new IllegalArgumentException("No collection with id : " + collection.getId()));

        existingCollection.setTitle(collection.getTitle());
        existingCollection.setDescription(collection.getDescription());
        existingCollection.setVisible(collection.isVisible());
        existingCollection.setLastUpdated(LocalDate.now());

        var c = collectionRepository.save(existingCollection);
        if (existingCollection.isVisible()) {
            collectionObserver.onCollectionUpdated(existingCollection, existingCollection.getUser().getId());
        }
        return c;
    }

    /// Attempts to remove a collection by its ID, retrying in case of concurrent update failures.
    ///
    ///
    /// @param id The ID of the collection to remove.
    /// @return `true` if the collection was deleted, `false` otherwise.
    public boolean removeCollection(long id) {
        while (true) {
            try {
                return collectionServiceWithFailure.removeCollection(id);
            } catch (OptimisticLockingFailureException e) {
                continue;
            }
        }
    }


  @Transactional
  public void delete(Long id){
    Objects.requireNonNull(id);

    var collection = findById(id).orElseThrow(() -> new IllegalArgumentException("No collection with id : " + id));
    var user = collection.getUser();
    if (user != null){ // c'est pas une collection globale ou la collection "Liked"
      Long userId = user.getId();
      if (collection.isVisible()) {
        collectionRepository.delete(collection);
        collectionObserver.onCollectionDeleted( collection, user.getId());
      }
    }
    collectionRepository.deleteById(id);
  }

    /**
     * Adds a book to a collection.
     *
     * @param collectionId The ID of the collection.
     * @param bookId The ID of the book.
     */
    @Transactional
    public void addBookToCollection(long collectionId, long bookId){
        var collection = collectionRepository.findByIdFetchBooksAndUser(collectionId).orElseThrow(() -> new IllegalArgumentException("No collection with id : " + collectionId));
        var book = bookService.findByIdFetchCategoriesAndAuthor(bookId).orElseThrow(() -> new IllegalArgumentException("No book with id : " + bookId));
        collection.getBooks().add(book);
        collectionRepository.save(collection);
        if (collection.isVisible()) {
            collectionObserver.onBookAddedToCollection(collection, bookId, collection.getUser().getId());
        }
    }

    /**
     * Removes a book from a collection.
     *
     * @param collectionId The ID of the collection.
     * @param bookId       The ID of the book to remove.
     */
    @Transactional
    public void removeBookFromCollection(Long collectionId, Long bookId){
        var collection = collectionRepository.findByIdFetchBooksAndUser(collectionId).orElseThrow(() -> new IllegalArgumentException("No collection with id : " + collectionId));
        var book = bookService.findByIdFetchCategoriesAndAuthor(bookId).orElseThrow(() -> new IllegalArgumentException("No book with id : " + bookId));
        collection.getBooks().remove(book);
        collectionRepository.save(collection);
    }

    /**
     * Creates a new collection and adds a book to it.
     *
     * @param username      The username of the owner.
     * @param newCollection The new collection to create.
     * @param bookId        The ID of the book to add to the collection.
     */
    @Transactional
    public void createCollectionAndAddABook(String username, BookCollection newCollection, long bookId){
        var c = collectionRepository.save(newCollection);
        userService.addCollectionToUser(username, c);
        addBookToCollection(c.getId(), bookId);
    }

    /**
     * Checks if the given principal is the owner of the collection.
     *
     * @param principal The user principal.
     * @param collection The collection to check ownership for.
     * @return {@code true} if the user owns the collection, otherwise {@code false}.
     */
    public static boolean isOwnerOfCollection(Principal principal, BookCollection collection) {
        if (principal == null) {
            return false;
        }
        var currentUser = principal.getName();
        var owner = collection.getUser();
        var likedCollectionOwner = collection.getOwner();

        return (owner != null && currentUser.equals(owner.getUsername())) ||
                (likedCollectionOwner != null && currentUser.equals(likedCollectionOwner.getUsername()));
    }

    /**
     * Determines if a collection is deletable by the given principal.
     *
     * @param principal  The user principal.
     * @param collection The collection to check.
     * @return {@code true} if the collection can be deleted, otherwise {@code false}.
     */
    public boolean isCollectionDeletable(Principal principal, BookCollection collection) {
        var isAdminOrOwner = RoleUtils.isAdmin(principal) || isOwnerOfCollection(principal, collection);

        var authorName = collection.getTitle().replace(" books", "");

        // vérifie si la collection correspond à une collection globale d'un auteur
        var isAuthorCollection = authorRepository.findAuthorCollection(authorName)
                .map(authorCollection -> authorCollection.getId().equals(collection.getId()))
                .orElse(false);

        return !isAuthorCollection && !collection.isLikedCollection() && isAdminOrOwner;
    }

    /***
     * @param search Search
     * @return Corresponding collection of BookCollection based on the search criteria and content including private collections
     */
    public List<BookCollection> searchIncludingPrivate(Search search) {
        return switch (search.criteria()) {
            case COLLECTIONS, ALL -> collectionRepository.findByTitleContainingIgnoreCase(search.content());
            case BOOKS, CATEGORIES, USERS, AUTHORS -> List.of();
        };
    }
}
