package fr.uge.booqin.repository.book;

import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.book.Category;
import fr.uge.booqin.hibernate.entity.book.LoanableBook;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface LoanableBookRepository extends CrudRepository<LoanableBook, Long> {

    @Override
    @Query("Select l from LoanableBook l left join fetch l.book left join fetch l.owner where l.id = :id")
    Optional<LoanableBook> findById(Long id);

    Set<LoanableBook> findAllByBookId(Long bookId);

    Set<LoanableBook> findAllByOwnerId(Long ownerId);
}