package fr.uge.booqin.service.book;

import fr.uge.booqin.hibernate.entity.book.LoanableBook;
import fr.uge.booqin.repository.book.BookRepository;
import fr.uge.booqin.repository.book.LoanableBookRepository;
import fr.uge.booqin.repository.cart.CartRepository;
import fr.uge.booqin.repository.cart.ReservationRepository;
import fr.uge.booqin.repository.user.UserRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceUnit;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service
@AllArgsConstructor
public class LoanableBookServiceWithFailure {
    private final LoanableBookRepository loanableBookRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final CartRepository cartRepository;
    private final ReservationRepository reservationRepository;
    @PersistenceUnit
    private final EntityManagerFactory emf;
    @PersistenceContext
    private final EntityManager em;

    /// Registers a set of loanable books for a user.
    ///
    /// @param userName The username of the book owner.
    /// @param bookId The ID of the book.
    /// @param quantity The number of copies available for loan.
    /// @return A set of loanable books.
    /// @throws NoSuchElementException If the user is not found.
    @Transactional
    public Set<LoanableBook> registerLoanForUser(String userName, long bookId, int quantity) {
        var bookOpt = bookRepository.findById(bookId);
        // if the book was deleted
        if (bookOpt.isEmpty()) {
            return Set.of();
        }
        var user = userRepository.findByUsername(userName).orElseThrow();
        var book = bookOpt.orElseThrow();
        var loanableBooks = IntStream.range(0, quantity).mapToObj(i -> {
            var loanableBook = new LoanableBook(book, user);
            em.persist(loanableBook);
            return loanableBook;
        }).collect(Collectors.toSet());
        book.addLoanableBooks(loanableBooks);
        return loanableBooks;
    }

    /// Removes a loanable book and cleans up related references.
    ///
    /// @param loanableBookId The ID of the loanable book to remove.
    /// @throws NoSuchElementException If the loanable book is not found.
    @Transactional
    public void removeLoanableBook(long loanableBookId) {
        var loanableBook = loanableBookRepository.findById(loanableBookId).orElseThrow();
        cartRepository.findAllByItemsContaining(loanableBook).forEach(cart -> cart.getItems().remove(loanableBook));
        reservationRepository.findAllByBook(loanableBook).forEach(em::remove);
        loanableBook.getBook().removeLoanableBook(loanableBook);
        em.remove(loanableBook);
    }
}
