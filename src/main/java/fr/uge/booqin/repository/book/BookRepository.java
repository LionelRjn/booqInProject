package fr.uge.booqin.repository.book;

import fr.uge.booqin.hibernate.entity.book.Book;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BookRepository extends CrudRepository<Book, Long> {
}