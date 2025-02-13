package fr.uge.booqin.repository.book;

import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.book.Category;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BookRepository extends CrudRepository<Book, Long> {
    @Query("SELECT b from Book b left join Category c where lower(b.author.name) LIKE lower(concat('%', :search,'%')) OR lower(b.name) like lower(concat('%', :search,'%')) OR exists(select  1 from Category cat where lower(cat.name) = lower(:search))")
    Iterable<Book> findByGlobalSearch(String search);

    Iterable<Book> findByAuthor_NameIsLikeIgnoreCase(String authorName);

    @Query("SELECT b from Book b left join fetch b.categories where :category member of b.categories")
    Iterable<Book> findByCategoriesContainingCategory(Category category);

    Iterable<Book> findByNameIsLikeIgnoreCase(String name);
}