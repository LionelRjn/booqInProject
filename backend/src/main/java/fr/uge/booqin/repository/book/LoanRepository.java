package fr.uge.booqin.repository.book;

import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.book.Category;
import fr.uge.booqin.hibernate.entity.book.Loan;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/// Repository interface for managing {@link Loan} entities.
@Repository
public interface LoanRepository extends CrudRepository<Loan, Long> {
    @Query("""
            Select l from Loan l left join fetch l.borrower left join fetch l.book
                    Where l.borrower.id = :id
            """)
    List<Loan> findAllByBorrowerIdFetchBook(Long id);

}