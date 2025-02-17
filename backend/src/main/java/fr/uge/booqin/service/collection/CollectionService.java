package fr.uge.booqin.service.collection;

import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.model.searchbar.Search;
import fr.uge.booqin.repository.collection.CollectionRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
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

    @Transactional
    public void updateAfterEdit(BookCollection collection){
        var existingCollection = collectionRepository.findById(collection.getId())
                .orElseThrow(() -> new IllegalArgumentException("No collection with id : " + collection.getId()));

        existingCollection.setTitle(collection.getTitle());
        existingCollection.setDescription(collection.getDescription());
        existingCollection.setVisible(collection.isVisible());
        existingCollection.setLastUpdated(LocalDate.now());

        collectionRepository.save(existingCollection);
    }

    @Transactional
    public void delete(Long id){
        collectionRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("No collection with id : " + id));
        collectionRepository.deleteById(id);
    }
}
