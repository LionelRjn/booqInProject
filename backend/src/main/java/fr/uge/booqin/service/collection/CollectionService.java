package fr.uge.booqin.service.collection;

import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.model.searchbar.Search;
import fr.uge.booqin.repository.collection.CollectionRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@AllArgsConstructor
@Service
public class CollectionService {

    private final CollectionRepository collectionRepository;

    /***
     * @param search Search
     * @return Corresponding collection of BookCollection based on the search criteria and content
     */
    public List<BookCollection> search(Search search) {
        return switch (search.criteria()) {
            case COLLECTIONS, ALL -> collectionRepository.findByTitleContainingIgnoreCase(search.content());
            case BOOKS, CATEGORIES, USERS, AUTHORS -> List.of();
        };
    }

    public void populateMockData() {
        var c1 = collectionRepository.save(withTitle("Harry Potter"));
        var c2 = collectionRepository.save(withTitle("Les aventures de Harry potter vol.4"));
        var c3 = collectionRepository.save(withTitle("Hunger Games"));
    }
    private BookCollection withTitle(String title) {
        BookCollection bookCollection = new BookCollection();
        bookCollection.setTitle(title);
        return bookCollection;
    }
}
