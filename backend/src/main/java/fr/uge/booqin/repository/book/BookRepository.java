package fr.uge.booqin.repository.book;

import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.book.Category;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookRepository extends CrudRepository<Book, Long> {
    @Query("SELECT b from Book b left join fetch b.categories left join fetch b.author where lower(b.author.name) LIKE lower(concat('%', :search,'%')) OR lower(b.title) like lower(concat('%', :search,'%')) OR exists(select  1 from Category cat where cat member of b.categories AND lower(cat.name) Like lower(concat('%', :search,'%')))")
    List<Book> findByGlobalSearch(String search);

    List<Book> findByAuthor_NameContainingIgnoreCase(String authorName);

    List<Book> findByCategoriesIsContaining(Category category);

    List<Book> findByTitleContainingIgnoreCase(String title);
}