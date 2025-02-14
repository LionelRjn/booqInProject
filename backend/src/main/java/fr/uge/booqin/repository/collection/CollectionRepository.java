package fr.uge.booqin.repository.collection;

import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CollectionRepository extends CrudRepository<BookCollection, Long> {

    public Iterable<BookCollection> findByTitleContainingIgnoreCase(String title);
}