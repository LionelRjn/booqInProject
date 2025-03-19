package fr.uge.booqin.repository.book;

import fr.uge.booqin.hibernate.entity.book.Loan;
import fr.uge.booqin.hibernate.entity.book.ShippingLabel;
import fr.uge.booqin.utils.MockBookUtils;
import fr.uge.booqin.utils.MockUserUtils;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static fr.uge.booqin.utils.MockBookUtils.buildLoanableBook;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
public class LoanRepositoryTest {

    @Autowired
    private LoanRepository loanRepository;

    @Autowired
    private TestEntityManager em;

    @Test
    public void shouldGetAllLoansFromBorrower() {
        var b1 = em.persist(MockBookUtils.buildMockBook("Harry Potter", "Sami", "loremploremp ipsum loremp ipsum loremp ipsum loremp ipsum  ipsum", Set.of()));
        var b2 =em.persist( MockBookUtils.buildMockBook("Hunger Games", "Lionel", "Une histoire de fou avec un protagoniste qui s'appelle pas Potter.", Set.of()));
        var b3 =em.persist( MockBookUtils.buildMockBook("L'Histoire de France avec un grand H", "Samuel Jackson Jr", "Dans cet ouvrage S. Jackson Jr parle de la naissance de la france.", Set.of()));

        var owner = em.persist(MockUserUtils.withUsername("Sami"));
        var borrower = em.persist(MockUserUtils.withUsername("Yann"));
        var otherBorrower = em.persist(MockUserUtils.withUsername("Bob"));
        var label1 = em.persist(new ShippingLabel(owner, borrower));
        var label2 = em.persist(new ShippingLabel(owner, otherBorrower));

        var loan1 = em.persist( new Loan(owner, borrower, em.persist(buildLoanableBook(b1, owner)), Loan.PaymentType.CREDIT_CARD, label1));
        var loan2 = em.persist( new Loan(owner, borrower, em.persist(buildLoanableBook(b2, owner)), Loan.PaymentType.CREDIT_CARD, label1));
        var loan3 = em.persist( new Loan(owner, borrower, em.persist(buildLoanableBook(b3, owner)), Loan.PaymentType.CREDIT_CARD, label1));
        var loan4 = em.persist( new Loan(owner, otherBorrower, em.persist(buildLoanableBook(b2, owner)), Loan.PaymentType.CREDIT_CARD, label2));

        var borrowings = loanRepository.findAllByBorrowerIdFetchBookAndOwner(borrower.getId());
        Assertions.assertEquals(3, borrowings.size());
        Assertions.assertTrue(borrowings.containsAll(List.of(loan1, loan2, loan3)));
    }

    @Test
    public void shouldGetAllLoansFromOwner() {
        var b1 = em.persist(MockBookUtils.buildMockBook("Harry Potter", "Sami", "loremploremp ipsum loremp ipsum loremp ipsum loremp ipsum  ipsum", Set.of()));
        var b2 =em.persist( MockBookUtils.buildMockBook("Hunger Games", "Lionel", "Une histoire de fou avec un protagoniste qui s'appelle pas Potter.", Set.of()));
        var b3 =em.persist( MockBookUtils.buildMockBook("L'Histoire de France avec un grand H", "Samuel Jackson Jr", "Dans cet ouvrage S. Jackson Jr parle de la naissance de la france.", Set.of()));

        var owner = em.persist(MockUserUtils.withUsername("Sami"));
        var borrower = em.persist(MockUserUtils.withUsername("Yann"));
        var otherBorrower = em.persist(MockUserUtils.withUsername("Bob"));

        var label1 = em.persist( new ShippingLabel(owner, borrower));
        var label2 = em.persist(new ShippingLabel(owner, otherBorrower));
        var label3 = em.persist(new ShippingLabel(borrower, otherBorrower));

        var loan1 = em.persist( new Loan(owner, borrower, em.persist(buildLoanableBook(b1, owner)), Loan.PaymentType.CREDIT_CARD, label1));
        var loan2 = em.persist( new Loan(owner, borrower, em.persist(buildLoanableBook(b2, owner)), Loan.PaymentType.CREDIT_CARD, label1));
        var loan3 = em.persist( new Loan(owner, borrower, em.persist(buildLoanableBook(b3, owner)), Loan.PaymentType.CREDIT_CARD, label1));
        var loan4 = em.persist( new Loan(owner, otherBorrower, em.persist(buildLoanableBook(b2, owner)), Loan.PaymentType.CREDIT_CARD, label2));
        var loan5 = em.persist( new Loan(borrower, otherBorrower, em.persist(buildLoanableBook(b2, owner)), Loan.PaymentType.CREDIT_CARD, label3));

        var borrowingRequests = loanRepository.findAllByOwnerIdFetchBookAndBorrower(owner.getId());
        Assertions.assertEquals(4, borrowingRequests.size());
        Assertions.assertTrue(borrowingRequests.containsAll(List.of(loan1, loan2, loan3, loan4)));
    }

    @Test
    void testGetBorrowingDetails_Success() {
        var borrower = em.persist(MockUserUtils.withUsername("Sami"));
        var owner = em.persist(MockUserUtils.withUsername("Yann"));
        var book = em.persist(MockBookUtils.fromName("Java Programming"));
        var label = em.persist(new ShippingLabel(owner, borrower));
        var loan = em.persist(new Loan(owner, borrower, em.persist(buildLoanableBook(book, owner)), Loan.PaymentType.CREDIT_CARD, label));
        em.flush();

        Optional<Loan> foundLoan = loanRepository.getBorrowingDetails(loan.getId());

        assertTrue(foundLoan.isPresent());
        assertEquals(borrower.getUsername(), foundLoan.get().getBorrower().getUsername());
        assertEquals(owner.getUsername(), foundLoan.get().getOwner().getUsername());
        assertEquals(book.getTitle(), foundLoan.get().getLoanableBook().getBook().getTitle());
    }

    @Test
    void testGetBorrowingDetails_NotFound() {
        Optional<Loan> foundLoan = loanRepository.getBorrowingDetails(200L);
        assertFalse(foundLoan.isPresent());
    }
}
