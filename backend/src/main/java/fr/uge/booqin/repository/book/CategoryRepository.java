package fr.uge.booqin.repository.book;

import fr.uge.booqin.hibernate.entity.book.Category;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CategoryRepository extends CrudRepository<Category, Long> {

    Category findByName(String name);
}
