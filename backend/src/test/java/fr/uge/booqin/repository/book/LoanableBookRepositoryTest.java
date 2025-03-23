package fr.uge.booqin.repository.book;

import fr.uge.booqin.hibernate.entity.book.Loan;
import fr.uge.booqin.hibernate.entity.book.LoanableBook;
import fr.uge.booqin.hibernate.entity.book.ShippingLabel;
import fr.uge.booqin.utils.MockBookUtils;
import fr.uge.booqin.utils.MockUserUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
public class LoanableBookRepositoryTest {

    @Autowired
    private LoanableBookRepository loanableBookRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    public void testFindById() {
        var book = entityManager.persist(MockBookUtils.fromName("Java Programming"));
        var owner = entityManager.persist(MockUserUtils.withUsername("Sami"));
        LoanableBook loanableBook = entityManager.persist( new LoanableBook(book, owner));
        entityManager.flush();

        Optional<LoanableBook> foundLoanableBook = loanableBookRepository.findById(loanableBook.getId());

        assertTrue(foundLoanableBook.isPresent());
        assertEquals(loanableBook.getId(), foundLoanableBook.get().getId());
        assertEquals(book.getId(), foundLoanableBook.get().getBook().getId());
        assertEquals(owner.getId(), foundLoanableBook.get().getOwner().getId());
    }

    @Test
    public void testFindAllAvailableLoanableBook() {
        var book = entityManager.persist(MockBookUtils.fromName("Java Programming"));
        var owner1 = entityManager.persist(MockUserUtils.withUsername("Sami"));
        var owner2 = entityManager.persist(MockUserUtils.withUsername("Lionel"));
        LoanableBook loanableBook1 = entityManager.persist( new LoanableBook(book, owner1));
        LoanableBook loanableBook2 = entityManager.persist( new LoanableBook(book, owner2));
        LoanableBook nonLoanableBook = new LoanableBook(book, owner1);
        nonLoanableBook.setStatus(LoanableBook.Status.LOANED);
        nonLoanableBook = entityManager.persist(nonLoanableBook);
        entityManager.flush();

        Set<LoanableBook> availableLoanableBooks = loanableBookRepository.findAllAvailableLoanableBook(book.getId());

        assertEquals(2, availableLoanableBooks.size());
        assertTrue(availableLoanableBooks.contains(loanableBook1));
        assertTrue(availableLoanableBooks.contains(loanableBook2));
        assertFalse(availableLoanableBooks.contains(nonLoanableBook));
    }

    @Test
    public void testFindAllAvailableLoanableBook_NoAvailableBooks() {
        var book = entityManager.persist(MockBookUtils.fromName("Java Programming"));
        var owner = entityManager.persist(MockUserUtils.withUsername("Sami"));
        LoanableBook nonLoanableBook = new LoanableBook(book, owner);
        nonLoanableBook.setStatus(LoanableBook.Status.LOANED);
        nonLoanableBook = entityManager.persist(nonLoanableBook);
        entityManager.flush();

        Set<LoanableBook> availableLoanableBooks = loanableBookRepository.findAllAvailableLoanableBook(book.getId());

        assertTrue(availableLoanableBooks.isEmpty());
    }

    @Test
    public void testFindAllByOwnerFetchBooks() {
        var book = entityManager.persist(MockBookUtils.fromName("Java Programming"));
        var owner = entityManager.persist(MockUserUtils.withUsername("Yann"));
        var loanableBook1 = new LoanableBook(book, owner);
        var loanableBook2 = new LoanableBook(book, owner);

        loanableBookRepository.save(loanableBook1);
        loanableBookRepository.save(loanableBook2);

        var loanableBooks = loanableBookRepository.findAllByOwnerFetchBooks(owner);
        assertEquals(2, loanableBooks.size());
        loanableBooks.forEach(loanableBook -> assertEquals(owner, loanableBook.getOwner()));
    }

    @Test
    public void testFindAllByCurrentBorrowerFetchBooks() {
        var book = entityManager.persist(MockBookUtils.fromName("Java Programming"));
        var owner = entityManager.persist(MockUserUtils.withUsername("Yann"));
        var borrower = entityManager.persist(MockUserUtils.withUsername("Lionel"));
        var loanableBook2 = new LoanableBook(book, owner);
        loanableBookRepository.save(loanableBook2);

        var shippingLabel = entityManager.persist(new ShippingLabel(owner, borrower));
        var loan = entityManager.persist(new Loan(owner, borrower, book, Loan.PaymentType.CREDIT_CARD, shippingLabel));
        loanableBook2.setCurrentLoan(loan);

        var borrowedBooks = loanableBookRepository.findAllByCurrentBorrowerFetchBooks(borrower);
        assertEquals(1, borrowedBooks.size());
        borrowedBooks.forEach(loanableBook -> assertEquals(borrower, loanableBook.getCurrentLoan().getBorrower()));
    }
}