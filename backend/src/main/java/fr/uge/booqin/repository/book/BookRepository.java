package fr.uge.booqin.repository.book;

import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.book.Category;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BookRepository extends CrudRepository<Book, Long> {
    @Query("SELECT b from Book b left join fetch b.categories left join fetch b.author where lower(b.author.name) LIKE lower(concat('%', :search,'%')) OR lower(b.name) like lower(concat('%', :search,'%')) OR exists(select  1 from Category cat where cat member of b.categories AND lower(cat.name) Like lower(concat('%', :search,'%')))")
    Iterable<Book> findByGlobalSearch(String search);

    Iterable<Book> findByAuthor_NameContainingIgnoreCase(String authorName);

    Iterable<Book> findByCategoriesIsContaining(Category category);

    Iterable<Book> findByNameContainingIgnoreCase(String name);
}