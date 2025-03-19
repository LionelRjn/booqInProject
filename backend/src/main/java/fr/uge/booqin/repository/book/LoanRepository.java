package fr.uge.booqin.repository.book;

import fr.uge.booqin.hibernate.entity.book.Loan;
import fr.uge.booqin.hibernate.entity.book.LoanableBook;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/// Repository interface for managing {@link Loan} entities.
@Repository
public interface LoanRepository extends CrudRepository<Loan, Long> {
    @Query("""
            Select l from Loan l left join fetch l.borrower left join fetch l.loanableBook left join fetch l.loanableBook.book left join fetch l.owner
                    Where l.borrower.id = :id
            """)
    List<Loan> findAllByBorrowerIdFetchBookAndOwner(Long id);

    @Query("""
            Select l from Loan l left join fetch l.owner left join fetch l.loanableBook left join fetch l.loanableBook.book left join fetch l.borrower left join fetch l.shippingLabel
                    Where l.owner.id = :id
            """)
    List<Loan> findAllByOwnerIdFetchBookAndBorrower(Long id);

    List<Loan> findAllByBorrowerId(Long id);

    @Query("""
            select l from Loan l left join fetch l.owner o left join fetch l.borrower b
            left join fetch o.address left join fetch b.address where l.id = :id
            """)
    Optional<Loan> findByIdWithLenderAndBorrowerDetails(long id);

    @Query("""
            Select l from Loan l left join fetch l.borrower b left join fetch l.loanableBook left join fetch l.loanableBook.book bo left join fetch l.owner o
            left join fetch bo.author Where l.id = :id
            """)
    Optional<Loan> getBorrowingDetails(Long id);

    List<Loan> findAllByLoanableBook(LoanableBook loanableBook);
}