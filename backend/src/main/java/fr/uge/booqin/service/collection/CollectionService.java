package fr.uge.booqin.service.collection;

import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.repository.collection.CollectionRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@AllArgsConstructor
@Service
public class CollectionService {

    private final CollectionRepository collectionRepository;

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
}
