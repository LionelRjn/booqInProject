package fr.uge.booqin.repository.book;

import fr.uge.booqin.hibernate.entity.book.Author;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

public interface AuthorRepository extends CrudRepository<Author, Long> {
    Optional<Author> findByNameContainingIgnoreCase(String name);
}
