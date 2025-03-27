package fr.uge.booqin.service.book;

import fr.uge.booqin.hibernate.entity.book.Loan;
import fr.uge.booqin.hibernate.entity.book.LoanableBook;
import fr.uge.booqin.hibernate.entity.book.PaymentType;
import fr.uge.booqin.hibernate.entity.book.ShippingLabel;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.repository.book.LoanableBookRepository;
import fr.uge.booqin.repository.cart.ReservationRepository;
import fr.uge.booqin.repository.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static fr.uge.booqin.utils.MockBookUtils.fromName;
import static fr.uge.booqin.utils.MockUserUtils.withUsername;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class LoanableBookServiceTest {

    @MockitoBean
    private LoanableBookRepository loanableBookRepository;
    
    @MockitoBean
    private LoanableBookServiceWithFailure loanableBookServiceWithFailure;
    
    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private ReservationRepository reservationRepository;

    @MockitoBean
    private SelectionByOwnerBorrowingHistoryStrategy selectionByOwnerBorrowingHistoryStrategy;

    @Autowired
    private LoanableBookService loanableBookService;

    private User owner;
    private User borrower;
    private LoanableBook loanableBook;
    private Loan loan;

    @BeforeEach
    public void setUp() {
        owner = withUsername("toto");
        borrower = withUsername("titi");
        var book = fromName("Super book");
        loanableBook = new LoanableBook(book, owner);
        var shippingLabel = new ShippingLabel(owner, borrower);
        loan = new Loan(owner, borrower, book, PaymentType.CREDIT_CARD, shippingLabel);
    }

    @Test
    public void testFetchToLendCollection_ReturnsPage() {
        var pageable = PageRequest.of(0, 5, Sort.by("status").descending().and(Sort.by("book.title").ascending()));
        var page = new PageImpl<>(List.of(loanableBook));

        when(loanableBookRepository.findAllByOwnerWithLoanInfo(owner, pageable)).thenReturn(page);

        var result = loanableBookService.fetchToLendCollection(owner, 0, 5);

        assertEquals(1, result.getTotalElements());
        assertEquals(loanableBook, result.getContent().get(0));
    }

    @Test
    public void testFetchBorrowedCollection_ReturnsPage() {
        var pageable = PageRequest.of(0, 5, Sort.by("status").descending().and(Sort.by("book.title").ascending()));
        var page = new PageImpl<>(List.of(loanableBook));

        when(loanableBookRepository.findAllByCurrentLoan_Borrower(borrower, pageable)).thenReturn(page);

        var result = loanableBookService.fetchBorrowedCollection(borrower, 0, 5);

        assertEquals(1, result.getTotalElements());
        assertEquals(loanableBook, result.getContent().get(0));
    }

    @Test
    public void testFetchToLendCollection_NullUser() {
        assertThrows(NullPointerException.class, () -> loanableBookService.fetchToLendCollection(null, 0, 5));
    }

    @Test
    public void testFetchBorrowedCollection_NullUser() {
        assertThrows(NullPointerException.class, () -> loanableBookService.fetchBorrowedCollection(null, 0, 5));
    }

    @Test
    public void testRemoveLoanableBookSuccess() {
        when(loanableBookRepository.findById(1L)).thenReturn(Optional.of(loanableBook));
        doNothing().when(loanableBookServiceWithFailure).removeLoanableBook(1L);
        
        var result = loanableBookService.removeLoanableBook(owner.getUsername(), 1L);
        
        assertTrue(result);
    }

    @Test
    public void testRemoveLoanableBookFailureWrongOwner() {
        when(loanableBookRepository.findById(1L)).thenReturn(Optional.of(loanableBook));
        
        var result = loanableBookService.removeLoanableBook("wrongUser", 1L);
        
        assertFalse(result);
    }

    @Test
    public void testUpdateLoanableBookStatusSuccess() {
        loanableBook.setCurrentLoan(loan);
        loanableBook.setStatus(LoanableBook.Status.SHIPPING);
        when(loanableBookRepository.findById(1L)).thenReturn(Optional.of(loanableBook));
        
        var result = loanableBookService.updateLoanableBookStatus(borrower.getUsername(), 1L);
        assertTrue(result);
        assertEquals(LoanableBook.Status.LOANED, loanableBook.getStatus());

        result = loanableBookService.updateLoanableBookStatus(borrower.getUsername(), 1L);
        assertTrue(result);
        assertEquals(LoanableBook.Status.RETURNED_OR_NEED_TO_BE_RETURNED, loanableBook.getStatus());

        result = loanableBookService.updateLoanableBookStatus(owner.getUsername(), 1L);
        assertTrue(result);
        assertEquals(LoanableBook.Status.LOANABLE, loanableBook.getStatus());
    }

    @Test
    public void testWrongSideUpdateLoanableBookStatusFail() {
        loanableBook.setCurrentLoan(loan);
        when(loanableBookRepository.findById(1L)).thenReturn(Optional.of(loanableBook));

        loanableBook.setStatus(LoanableBook.Status.SHIPPING);
        var result = loanableBookService.updateLoanableBookStatus(owner.getUsername(), 1L);
        assertFalse(result);
        assertEquals(LoanableBook.Status.SHIPPING, loanableBook.getStatus());

        loanableBook.setStatus(LoanableBook.Status.LOANED);
        result = loanableBookService.updateLoanableBookStatus(owner.getUsername(), 1L);
        assertFalse(result);
        assertEquals(LoanableBook.Status.LOANED, loanableBook.getStatus());

        loanableBook.setStatus(LoanableBook.Status.LOANABLE);
        result = loanableBookService.updateLoanableBookStatus(owner.getUsername(), 1L);
        assertFalse(result);
        assertEquals(LoanableBook.Status.LOANABLE, loanableBook.getStatus());

        loanableBook.setStatus(LoanableBook.Status.RETURNED_OR_NEED_TO_BE_RETURNED);
        result = loanableBookService.updateLoanableBookStatus(borrower.getUsername(), 1L);
        assertFalse(result);
        assertEquals(LoanableBook.Status.RETURNED_OR_NEED_TO_BE_RETURNED, loanableBook.getStatus());

        loanableBook.setStatus(LoanableBook.Status.LOANABLE);
        result = loanableBookService.updateLoanableBookStatus(borrower.getUsername(), 1L);
        assertFalse(result);
        assertEquals(LoanableBook.Status.LOANABLE, loanableBook.getStatus());
    }

    @Test
    public void testRegisterLoanableBookForUser_InvalidQuantity() {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> {
            loanableBookService.registerLoanableBookForUser(owner.getUsername(), 1L, 0);
        });
        assertEquals("quantity must be greater than zero", thrown.getMessage());
    }

    @Test
    public void testRemoveLoanableBook_OptimisticLockFailure() {
        when(loanableBookRepository.findById(1L)).thenReturn(Optional.of(loanableBook));
        doThrow(new OptimisticLockingFailureException("Simulated failure"))
            .doNothing()
            .when(loanableBookServiceWithFailure).removeLoanableBook(1L);

        boolean result = loanableBookService.removeLoanableBook(owner.getUsername(), 1L);
        
        assertTrue(result);
    }

    @Test
    void testRetrieveAllAvailableLoanableBooksForUser_Integration() {
        loanableBook.setStatus(LoanableBook.Status.LOANABLE);

        Long bookId = 1L;
        when(loanableBookRepository.findAllAvailableLoanableBook(anyLong()))
                .thenReturn(Set.of(loanableBook));
        when(reservationRepository.findReservationByBook(any()))
                .thenReturn(Optional.empty());

        var result = loanableBookService.retrieveAllAvailableLoanableBooksForUser(borrower, bookId);

        assertEquals(1, result.size());
        assertEquals(loanableBook, result.get(0));
    }

    @Test
    void testFindBestLoanableBookCandidate_Integration() {
        loanableBook.setStatus(LoanableBook.Status.LOANABLE);
        when(loanableBookRepository.findAllAvailableLoanableBook(anyLong()))
                .thenReturn(Set.of(loanableBook));
        when(reservationRepository.findReservationByBook(any()))
                .thenReturn(Optional.empty());
        when(selectionByOwnerBorrowingHistoryStrategy.selection(any()))
                .thenReturn(Optional.of(loanableBook));

        var result = loanableBookService.findBestLoanableBookCandidate(borrower, 1L);

        assertTrue(result.isPresent());
        assertEquals(loanableBook, result.get());
    }
}
