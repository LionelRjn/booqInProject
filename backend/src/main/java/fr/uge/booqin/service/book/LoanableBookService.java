package fr.uge.booqin.service.book;

import fr.uge.booqin.hibernate.entity.book.LoanableBook;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.repository.book.LoanRepository;
import fr.uge.booqin.repository.book.LoanableBookRepository;
import fr.uge.booqin.repository.cart.ReservationRepository;
import fr.uge.booqin.repository.user.UserRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
@AllArgsConstructor()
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

    public void registerLoanableBookForUser(String userName, Long bookId, int quantity) {
        Objects.requireNonNull(userName, "User must not be null");
        Objects.requireNonNull(bookId, "The bookId must not be null");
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

    @Transactional
    public Set<LoanableBook> fetchToLendCollection(User user) {
        return loanableBookRepository.findAllByOwner(user);
    }

    @Transactional
    public Set<LoanableBook> fetchBorrowedCollection(User user) {
        return loanableBookRepository.findAllByCurrentBorrower(user);
    }

    public void removeLoanableBook(long loanableBookId) {
        while (true) {
            try {
                loanableBookServiceWithFailure.removeLoanableBook(loanableBookId);
                return;
            } catch (OptimisticLockingFailureException e) {
                continue;
            }
        }
    }

    public void markLoanableBookAsShipped(long id, User borrower) {
        loanableBookServiceWithFailure.markLoanableBookAsShipped(id, borrower);
    }

    @Transactional
    public void updateLoanableBookStatus(long id) {
        var loanableBook = loanableBookRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("No loanable book found with id: " + id));
        var currentStatus = loanableBook.getStatus();
        var nextStatus = currentStatus.nextStatusValue();
        if (nextStatus == LoanableBook.Status.LOANABLE) {
            loanableBook.setCurrentBorrower(null);
        }
        loanableBook.setStatus(nextStatus);
    }
}