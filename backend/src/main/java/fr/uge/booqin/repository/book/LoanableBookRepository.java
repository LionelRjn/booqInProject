package fr.uge.booqin.repository.book;

import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.book.LoanableBook;
import fr.uge.booqin.hibernate.entity.user.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/// <summary>
/// The `LoanableBookRepository` interface is a Spring Data repository responsible for managing
/// database operations related to loanable books.
/// </summary>
@Repository
public interface LoanableBookRepository extends CrudRepository<LoanableBook, Long> {

    /// <summary>
    /// Retrieves a loanable book by its ID, fetching associated book and owner details in a single query.
    /// </summary>
    @Override
    @Query("Select l from LoanableBook l left join fetch l.book left join fetch l.owner where l.id = :id")
    Optional<LoanableBook> findById(Long id);

    /// <summary>
    /// Retrieves all available loanable books for a specific book ID.
    /// A loanable book is considered available if its status is `LOANABLE`.
    /// </summary>
    @Query("Select l from LoanableBook l left join fetch l.book left join fetch l.owner where l.book.id = :bookId AND l.status = fr.uge.booqin.hibernate.entity.book.LoanableBook.Status.LOANABLE")
    Set<LoanableBook> findAllAvailableLoanableBook(Long bookId);

    /// Finds all loanable books owned by a specific user, fetching the associated book details.
    ///
    /// @param owner The user who owns the loanable books.
    /// @return A set of `LoanableBook` entities owned by the user.
    @EntityGraph(attributePaths = {
            "book",
            "currentLoan",
            "currentLoan.borrower"
    })
    @Query("SELECT l FROM LoanableBook l WHERE l.owner = :owner")
    Page<LoanableBook> findAllByOwnerWithLoanInfo(User owner, Pageable pageable);

    /// Finds all loanable books currently borrowed by a specific user, fetching the associated book details.
    ///
    /// @param borrower The user who is currently borrowing the books.
    /// @return A set of `LoanableBook` entities currently borrowed by the user.
    @EntityGraph(attributePaths = {
            "book", "owner"
    })
    Page<LoanableBook> findAllByCurrentLoan_Borrower(User borrower, Pageable pageable);

    Set<LoanableBook> findAllByBook(Book book);

    @Query("SELECT lb FROM LoanableBook lb WHERE lb.status = :status AND lb.stateChangeDateTime < :oneWeekAgo")
    List<LoanableBook> findBooksInStatusForMoreThanOneWeek(@Param("status") LoanableBook.Status status , @Param("oneWeekAgo") Instant oneWeekAgo);
}