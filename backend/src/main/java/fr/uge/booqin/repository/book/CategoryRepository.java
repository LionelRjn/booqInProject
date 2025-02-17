package fr.uge.booqin.repository.book;

import fr.uge.booqin.hibernate.entity.book.Category;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CategoryRepository extends CrudRepository<Category, Long> {

    Optional<Category> findByName(String name);

    Optional<Category> findByNameIgnoreCase(String name);
    
    Optional<Category> findByNameContainingIgnoreCase(String name);
}
