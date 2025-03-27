package fr.uge.booqin.repository.book;

import fr.uge.booqin.hibernate.entity.book.Loan;
import fr.uge.booqin.hibernate.entity.book.LoanableBook;
import fr.uge.booqin.hibernate.entity.book.PaymentType;
import fr.uge.booqin.hibernate.entity.book.ShippingLabel;
import fr.uge.booqin.utils.MockBookUtils;
import fr.uge.booqin.utils.MockUserUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.PageRequest;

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
    public void testFindAllByOwnerWithLoanInfo() {
        var book = entityManager.persist(MockBookUtils.fromName("Java Programming"));
        var owner = entityManager.persist(MockUserUtils.withUsername("Yann"));
        var borrower = entityManager.persist(MockUserUtils.withUsername("Lionel"));
        var lb1 = entityManager.persist(new LoanableBook(book, owner));
        var lb2 = entityManager.persist(new LoanableBook(book, owner));
        var shippingLabel = entityManager.persist(new ShippingLabel(owner, borrower));
        var loan = entityManager.persist(new Loan(owner, borrower, book, PaymentType.CREDIT_CARD, shippingLabel));
        lb2.setCurrentLoan(loan);
        loanableBookRepository.save(lb2);

        var result = loanableBookRepository.findAllByOwnerWithLoanInfo(owner, PageRequest.of(0, 10));
        assertEquals(2, result.getTotalElements());
        assertTrue(result.getContent().stream().allMatch(lb -> lb.getOwner().equals(owner)));
        assertNotNull(result.getContent().get(1).getBook());
        assertNotNull(result.getContent().get(1).getCurrentLoan());
        assertNotNull(result.getContent().get(1).getCurrentLoan().getBorrower());
    }

    @Test
    public void testFindAllByCurrentLoan_Borrower() {
        var book = entityManager.persist(MockBookUtils.fromName("Java Programming"));
        var owner = entityManager.persist(MockUserUtils.withUsername("Yann"));
        var borrower = entityManager.persist(MockUserUtils.withUsername("Lionel"));
        var lb1 = entityManager.persist(new LoanableBook(book, owner));
        var lb2 = entityManager.persist(new LoanableBook(book, owner));
        var shippingLabel = entityManager.persist(new ShippingLabel(owner, borrower));
        var loan = entityManager.persist(new Loan(owner, borrower, book, PaymentType.CREDIT_CARD, shippingLabel));
        lb2.setCurrentLoan(loan);
        loanableBookRepository.save(lb2);

        var result = loanableBookRepository.findAllByCurrentLoan_Borrower(borrower, PageRequest.of(0, 10));
        assertEquals(1, result.getTotalElements());
        assertEquals(borrower, result.getContent().get(0).getCurrentLoan().getBorrower());
        assertNotNull(result.getContent().get(0).getBook());
        assertNotNull(result.getContent().get(0).getOwner());
    }

    @Test
    public void testFindAllByOwnerWithLoanInfoEmptyPage() {
        var anotherUser = entityManager.persist(MockUserUtils.withUsername("Lionel"));
        var result = loanableBookRepository.findAllByOwnerWithLoanInfo(anotherUser, PageRequest.of(0, 10));
        assertTrue(result.isEmpty());
    }

    @Test
    public void testFindAllByCurrentLoan_BorrowerEmptyPage() {
        var user = entityManager.persist(MockUserUtils.withUsername("Yann"));

        var result = loanableBookRepository.findAllByCurrentLoan_Borrower(user, PageRequest.of(0, 10));
        assertTrue(result.isEmpty());
    }

    @Test
    public void testFindAllByOwnerWithLoanInfoPaginationLimit() {
        var book = entityManager.persist(MockBookUtils.fromName("Java Programming"));
        var owner = entityManager.persist(MockUserUtils.withUsername("Yann"));
        var borrower = entityManager.persist(MockUserUtils.withUsername("Lionel"));
        var lb1 = entityManager.persist(new LoanableBook(book, owner));
        var lb2 = entityManager.persist(new LoanableBook(book, owner));
        var shippingLabel = entityManager.persist(new ShippingLabel(owner, borrower));
        var loan = entityManager.persist(new Loan(owner, borrower, book, PaymentType.CREDIT_CARD, shippingLabel));
        lb2.setCurrentLoan(loan);
        loanableBookRepository.save(lb2);

        var firstPage = loanableBookRepository.findAllByOwnerWithLoanInfo(owner, PageRequest.of(0, 1));
        var secondPage = loanableBookRepository.findAllByOwnerWithLoanInfo(owner, PageRequest.of(1, 1));

        assertEquals(1, firstPage.getNumberOfElements());
        assertEquals(1, secondPage.getNumberOfElements());
        assertNotEquals(firstPage.getContent().get(0).getId(), secondPage.getContent().get(0).getId());
    }
}