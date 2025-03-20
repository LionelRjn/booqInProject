package fr.uge.booqin.service.book;

import fr.uge.booqin.hibernate.entity.book.LoanableBook;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.repository.book.LoanableBookRepository;
import fr.uge.booqin.repository.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.Optional;
import java.util.Set;

import static fr.uge.booqin.utils.MockBookUtils.fromName;
import static fr.uge.booqin.utils.MockUserUtils.withUsername;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
@AutoConfigureMockMvc
public class LoanableBookServiceTest {

    @MockitoBean
    private LoanableBookRepository loanableBookRepository;
    
    @MockitoBean
    private LoanableBookServiceWithFailure loanableBookServiceWithFailure;
    
    @MockitoBean
    private UserRepository userRepository;

    @Autowired
    private LoanableBookService loanableBookService;

    private User owner;
    private User borrower;
    private LoanableBook loanableBook;

    @BeforeEach
    public void setUp() {
        owner = withUsername("toto");
        borrower = withUsername("titi");
        loanableBook = new LoanableBook(fromName("Super book"), owner);
    }

    @Test
    public void testFetchToLendCollection() {
        when(loanableBookRepository.findAllByOwnerFetchBooks(owner)).thenReturn(Set.of(loanableBook));
        
        var result = loanableBookService.fetchToLendCollection(owner);
        
        assertEquals(1, result.size());
        assertTrue(result.contains(loanableBook));
    }

    @Test
    public void testFetchBorrowedCollection() {
        when(loanableBookRepository.findAllByCurrentBorrowerFetchBooks(borrower)).thenReturn(Set.of(loanableBook));
        
        var result = loanableBookService.fetchBorrowedCollection(borrower);
        
        assertEquals(1, result.size());
        assertTrue(result.contains(loanableBook));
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
    public void testMarkLoanableBookAsShipped() {
        when(loanableBookRepository.findById(1L)).thenReturn(Optional.of(loanableBook));
        
        loanableBookService.markLoanableBookAsShipped(borrower, 1L);
        
        assertEquals(LoanableBook.Status.SHIPPING, loanableBook.getStatus());
        assertEquals(borrower, loanableBook.getCurrentBorrower());
    }

    @Test
    public void testUpdateLoanableBookStatusSuccess() {
        loanableBook.setCurrentBorrower(borrower);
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
        loanableBook.setCurrentBorrower(borrower);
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
    public void testMarkLoanableBookAsShipped_NotFound() {
        when(loanableBookRepository.findById(1L)).thenReturn(Optional.empty());
        
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> {
            loanableBookService.markLoanableBookAsShipped(borrower, 1L);
        });
        assertEquals("No loanable book found with id: 1", thrown.getMessage());
    }
}
