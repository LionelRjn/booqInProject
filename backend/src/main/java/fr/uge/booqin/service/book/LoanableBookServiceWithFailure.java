package fr.uge.booqin.service.book;

import fr.uge.booqin.hibernate.entity.book.LoanableBook;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.repository.book.BookRepository;
import fr.uge.booqin.repository.book.LoanRepository;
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

import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service
@AllArgsConstructor
public class LoanableBookServiceWithFailure {
    private final LoanRepository loanRepository;
    private final LoanableBookRepository loanableBookRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final CartRepository cartRepository;
    private final ReservationRepository reservationRepository;
    @PersistenceUnit
    private final EntityManagerFactory emf;
    @PersistenceContext
    private final EntityManager em;

    @Transactional
    public Set<LoanableBook> registerLoanForUser(String userName, long bookId, int quantity) {
        var bookOpt = bookRepository.findById(bookId);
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

    @Transactional
    public void markLoanableBookAsShipped(long id, User borrower) {
        var loanableBook = loanableBookRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("No loanable book found with id: " + id));
        loanableBook.setStatus(LoanableBook.Status.SHIPPING);
        loanableBook.setCurrentBorrower(borrower);
        loanableBookRepository.save(loanableBook);
    }

    @Transactional
    public void removeLoanableBook(long loanableBookId) {
        var loanableBook = loanableBookRepository.findById(loanableBookId).orElseThrow();
        cartRepository.findAllByItemsContaining(loanableBook).forEach(cart -> {
            cart.getItems().remove(loanableBook);
        });
        reservationRepository.findAllByBook(loanableBook).forEach(em::remove);
        loanableBook.getBook().removeLoanableBook(loanableBook);
        em.remove(loanableBook);
    }
}
