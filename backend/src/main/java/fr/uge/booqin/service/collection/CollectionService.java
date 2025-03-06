package fr.uge.booqin.service.collection;

import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.model.search.Search;
import fr.uge.booqin.repository.collection.CollectionRepository;
import fr.uge.booqin.service.book.AuthorService;
import fr.uge.booqin.service.book.BookService;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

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
    private final AuthorService authorService;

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

    public Optional<BookCollection> findById(Long id){
        Objects.requireNonNull(id);
        return collectionRepository.findById(id);
    }

    public Set<BookCollection> findAllByUserUsername(String username){
        Objects.requireNonNull(username);
        return collectionRepository.findAllByUserUsername(username);
    }

    @Transactional
    public void updateAfterEdit(BookCollection collection){
        Objects.requireNonNull(collection);
        var existingCollection = findById(collection.getId())
                .orElseThrow(() -> new IllegalArgumentException("No collection with id : " + collection.getId()));

        existingCollection.setTitle(collection.getTitle());
        existingCollection.setDescription(collection.getDescription());
        existingCollection.setVisible(collection.isVisible());
        existingCollection.setLastUpdated(LocalDate.now());

        collectionRepository.save(existingCollection);
    }

    @Transactional
    public void delete(Long id){
        Objects.requireNonNull(id);
        findById(id).orElseThrow(() -> new IllegalArgumentException("No collection with id : " + id));
        collectionRepository.deleteById(id);
    }

    @Transactional
    public void addBookToCollection(long collectionId, long bookId){
        var collection = collectionRepository.findByIdFetchBooks(collectionId).orElseThrow(() -> new IllegalArgumentException("No collection with id : " + collectionId));
        var book = bookService.findById(bookId).orElseThrow(() -> new IllegalArgumentException("No book with id : " + bookId));
        collection.getBooks().add(book);
        collectionRepository.save(collection);
    }

    @Transactional
    public void removeBookToCollection(long collectionId, long bookId){
        var collection = collectionRepository.findByIdFetchBooks(collectionId).orElseThrow(() -> new IllegalArgumentException("No collection with id : " + collectionId));
        var book = bookService.findById(bookId).orElseThrow(() -> new IllegalArgumentException("No book with id : " + bookId));
        collection.getBooks().remove(book);
        collectionRepository.save(collection);
    }

    /// Finds the collection containing all the books by an author.
    ///
    /// @param authorId The ID of the author whose book collection is being retrieved.
    /// @return An `Optional<BookCollection>` containing the author's books if found.
    @Transactional
    public Optional<BookCollection> findAuthorCollectionById(long authorId) {
        return authorService.findByIdFetchBooks(authorId)
                .map(author -> {
                    var collection = new BookCollection(author.getName() + "'s books", true, "", author.getBooks());
                    collection.setUser(null);
                    return collection;
                });
    }
}
