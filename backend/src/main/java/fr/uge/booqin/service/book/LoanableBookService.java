package fr.uge.booqin.service.book;

import fr.uge.booqin.hibernate.entity.book.LoanableBook;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.repository.book.LoanRepository;
import fr.uge.booqin.repository.book.LoanableBookRepository;
import fr.uge.booqin.repository.cart.ReservationRepository;
import fr.uge.booqin.repository.user.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/// A Service for managing loanable books.
@Service
@AllArgsConstructor
public class LoanableBookService {

    private final LoanableBookRepository loanableBookRepository;
    private final ReservationRepository reservationRepository;
    private final LoanableBookServiceWithFailure loanableBookServiceWithFailure;
    private final LoanRepository loanRepository;
    private final UserRepository userRepository;

    @Transactional
    public List<LoanableBook> retrieveAllAvailableLoanableBooksForUser(User user, Long bookId) {
        return loanableBookRepository.findAllAvailableLoanableBook(bookId).stream()
                .filter(l -> {
                    var res = reservationRepository.findReservationByBook(l);
                    return l.isLoanable() &&
                            (!l.getOwner().equals(user)) && // User can't loan its own book !
                            (res.isEmpty() || res.get().getExpiresAt().isBefore(LocalDateTime.now())); // If so reservation collection will take place in few time and delete it so counts it as empty !
                }).toList();
    }

    /// <summary>
    /// Selects the best Loanable Book from the provided list based on the owner's borrowing history.
    /// The owner with the highest number of borrowed books is prioritized to ensure fairness and encourage participation.
    /// </summary>
    /// <param name="loanableBooks">The list of Loanable Books to evaluate.</param>
    /// <returns>The Loanable Book whose owner has the highest number of borrowed books.</returns>
    /// <exception cref="IllegalArgumentException">Thrown if the input list is empty or invalid.</exception>
    private LoanableBook selectLoanableBookByOwnerBorrowingHistory(List<LoanableBook> loanableBooks) {
        if (loanableBooks.isEmpty()) {
            return null;
        }
        // Initialize with the first book as the default candidate
        var chosenLoanableBook = loanableBooks.get(0); // Valid since the list size is checked prior to this
        var chosenOwnerBookBorrowedCount = loanRepository.findAllByBorrowerIdFetchBookAndOwner(chosenLoanableBook.getOwner().getId()).size();

        for (var loanableBook : loanableBooks) {
            var ownerBookBorrowedCount = loanRepository.findAllByBorrowerIdFetchBookAndOwner(loanableBook.getOwner().getId()).size();
            if (ownerBookBorrowedCount > chosenOwnerBookBorrowedCount) {
                chosenOwnerBookBorrowedCount = ownerBookBorrowedCount;
                chosenLoanableBook = loanableBook;
            }
        }

        return chosenLoanableBook;
    }

    /// <summary>
    /// Finds the best Loanable Book candidate for the specified Book based on the owner's borrowing history.
    /// The selection prioritizes owners who have borrowed more books, ensuring fairness and encouraging participation.
    /// </summary>
    /// <param name="bookId">The ID of the book for which a loanable candidate is being searched.</param>
    /// <returns>An Optional containing the best Loanable Book candidate, or empty if no candidates are available.</returns>
    @Transactional
    public Optional<LoanableBook> findBestLoanableBookCandidate(User user, Long bookId) {
        var loanableBooks = retrieveAllAvailableLoanableBooksForUser(user, bookId);
        return Optional.ofNullable(selectLoanableBookByOwnerBorrowingHistory(loanableBooks));
    }

    /// Registers a book as loanable for a specific user.
    ///
    /// @param userName The username of the owner.
    /// @param bookId The ID of the book.
    /// @param quantity The number of copies available for loan.
    /// @throws NullPointerException If `userName` is `null`.
    /// @throws IllegalArgumentException If `quantity` is <= 0.
    public void registerLoanableBookForUser(String userName, long bookId, int quantity) {
        Objects.requireNonNull(userName, "User must not be null");
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be greater than zero");
        }
        while (true) {
            try {
                loanableBookServiceWithFailure.registerLoanForUser(userName, bookId, quantity);
                return;
            } catch (OptimisticLockingFailureException e) {
                continue;
            }
        }
    }

    /// Fetches all loanable books owned by a user.
    ///
    /// @param user The owner of the books.
    /// @return A set of loanable books.
    @Transactional
    public Set<LoanableBook> fetchToLendCollection(User user) {
        Objects.requireNonNull(user);
        return loanableBookRepository.findAllByOwnerFetchBooks(user);
    }

    /// Fetches all loanable books currently borrowed by a user.
    ///
    /// @param user The borrower.
    /// @return A set of borrowed books.
    @Transactional
    public Set<LoanableBook> fetchBorrowedCollection(User user) {
        Objects.requireNonNull(user);
        return loanableBookRepository.findAllByCurrentBorrowerFetchBooks(user);
    }

    /// Removes a loanable book if the user is its owner.
    ///
    /// @param userName The username of the owner.
    /// @param loanableBookId The ID of the loanable book to remove.
    /// @return `true` if the book was removed, otherwise `false`.
    /// @throws IllegalArgumentException If the book is not found.
    public boolean removeLoanableBook(String userName, long loanableBookId) {
        Objects.requireNonNull(userName);
        var loanableBook = loanableBookRepository.findById(loanableBookId).orElseThrow(() -> new IllegalArgumentException("No loanable book with id: " + loanableBookId));
        if (!userName.equals(loanableBook.getOwner().getUsername())) {
            return false;
        }
        while (true) {
            try {
                loanableBookServiceWithFailure.removeLoanableBook(loanableBookId);
                return true;
            } catch (OptimisticLockingFailureException e) {
                continue;
            }
        }
    }

    /// Marks a loanable book as shipped to a borrower.
    ///
    /// @param borrower The borrower receiving the book.
    /// @param loanableBookId The ID of the loanable book.
    @Transactional
    public void markLoanableBookAsShipped(User borrower, long loanableBookId) {
        Objects.requireNonNull(borrower);
        var loanableBook = loanableBookRepository.findById(loanableBookId).orElseThrow(() -> new IllegalArgumentException("No loanable book found with id: " + loanableBookId));
        loanableBook.setStatus(LoanableBook.Status.SHIPPING);
        loanableBook.setCurrentBorrower(borrower);
        loanableBookRepository.save(loanableBook);
    }

    /// Updates the status of a loanable book.
    ///
    /// @param userName The username of the user attempting the update.
    /// @param id The ID of the book.
    /// @return `true` if the status was updated, otherwise `false`.
    @Transactional
    public boolean updateLoanableBookStatus(String userName, long id) {
        Objects.requireNonNull(userName);
        var loanableBook = loanableBookRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("No loanable book found with id: " + id));
        var isOwner = userName.equals(loanableBook.getOwner().getUsername());
        var isBorrower = userName.equals(loanableBook.getCurrentBorrower().getUsername());
        if (!isOwner && !isBorrower) {
            return false;
        }
        var currentStatus = loanableBook.getStatus();
        var notTurnOfOwner = !currentStatus.isOwnerTurnToChangeStatus() && isOwner;
        var notTurnOfBorrower = !currentStatus.isBorrowerTurnToChangeStatus() && isBorrower;
        if (notTurnOfOwner || notTurnOfBorrower) {
            return false;
        }
        var nextStatus = currentStatus.nextStatusValue();
        if (nextStatus == LoanableBook.Status.LOANABLE) {
            loanableBook.setCurrentBorrower(null);
        }
        loanableBook.setStatus(nextStatus);
        return true;
    }
}