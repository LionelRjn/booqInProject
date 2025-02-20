package fr.uge.booqin.repository.collection;

import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CollectionRepository extends CrudRepository<BookCollection, Long> {

    public List<BookCollection> findByTitleContainingIgnoreCaseAndVisibleTrue(String title);
}