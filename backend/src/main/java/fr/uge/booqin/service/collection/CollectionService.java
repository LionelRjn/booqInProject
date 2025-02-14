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
    public Iterable<BookCollection> search(Search search) {
        return switch (search.criteria()) {
            case COLLECTIONS, ALL -> collectionRepository.findByTitleContainingIgnoreCase(search.content());
            case BOOKS, CATEGORIES, USERS, AUTHORS -> List.of();
        };
    }
}
