package fr.uge.booqin.repository.book;

import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.book.LoanableBook;
import fr.uge.booqin.hibernate.entity.cart.Cart;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.repository.cart.CartRepository;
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
class LoanableBookRepositoryTest {

    @Autowired
    private LoanableBookRepository loanableBookRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void testFindByIdFetchCategoriesAndAuthor() {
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
    void testFindAllAvailableLoanableBook() {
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
    void testFindAllAvailableLoanableBook_NoAvailableBooks() {
        var book = entityManager.persist(MockBookUtils.fromName("Java Programming"));
        var owner = entityManager.persist(MockUserUtils.withUsername("Sami"));
        LoanableBook nonLoanableBook = new LoanableBook(book, owner);
        nonLoanableBook.setStatus(LoanableBook.Status.LOANED);
        nonLoanableBook = entityManager.persist(nonLoanableBook);
        entityManager.flush();

        Set<LoanableBook> availableLoanableBooks = loanableBookRepository.findAllAvailableLoanableBook(book.getId());

        assertTrue(availableLoanableBooks.isEmpty());
    }
}