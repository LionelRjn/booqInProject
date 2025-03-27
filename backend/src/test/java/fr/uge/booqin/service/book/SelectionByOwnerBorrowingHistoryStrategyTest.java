package fr.uge.booqin.service.book;

import fr.uge.booqin.hibernate.entity.book.Loan;
import fr.uge.booqin.hibernate.entity.book.LoanableBook;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.repository.book.LoanRepository;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class SelectionByOwnerBorrowingHistoryStrategyTest {

    @Mock
    private LoanRepository loanRepository;

    @InjectMocks
    private SelectionByOwnerBorrowingHistoryStrategy strategy;

    @Test
    void selection_shouldReturnEmptyOptionalWhenListIsEmpty() {
        List<LoanableBook> emptyList = List.of();
        Optional<LoanableBook> result = strategy.selection(emptyList);
        assertTrue(result.isEmpty());
    }

    @Test
    void selection_shouldReturnTheOnlyBookWhenListHasOneElement() {
        LoanableBook book = mock(LoanableBook.class);
        when(book.getOwner()).thenReturn(mock(User.class));
        when(book.getOwner().getId()).thenReturn(1L);

        List<LoanableBook> singleElementList = List.of(book);
        when(loanRepository.findAllByBorrowerIdFetchBookAndOwner(1L)).thenReturn(List.of());

        Optional<LoanableBook> result = strategy.selection(singleElementList);

        assertTrue(result.isPresent());
        assertEquals(book, result.get());
    }

    @Test
    void selection_shouldReturnBookWithOwnerWhoBorrowedMoreBooks() {
        LoanableBook book1 = mock(LoanableBook.class);
        LoanableBook book2 = mock(LoanableBook.class);
        LoanableBook book3 = mock(LoanableBook.class);

        when(book1.getOwner()).thenReturn(mock(User.class));
        when(book2.getOwner()).thenReturn(mock(User.class));
        when(book3.getOwner()).thenReturn(mock(User.class));

        when(book1.getOwner().getId()).thenReturn(1L);
        when(book2.getOwner().getId()).thenReturn(2L);
        when(book3.getOwner().getId()).thenReturn(3L);

        List<LoanableBook> books = List.of(book1, book2, book3);

        when(loanRepository.findAllByBorrowerIdFetchBookAndOwner(1L)).thenReturn(List.of(mock(Loan.class)));
        when(loanRepository.findAllByBorrowerIdFetchBookAndOwner(2L)).thenReturn(List.of(
                mock(Loan.class),
                mock(Loan.class)
        ));
        when(loanRepository.findAllByBorrowerIdFetchBookAndOwner(3L)).thenReturn(List.of());

        Optional<LoanableBook> result = strategy.selection(books);

        assertTrue(result.isPresent());
        assertEquals(book2, result.get());

        verify(loanRepository).findAllByBorrowerIdFetchBookAndOwner(2L);
        verify(loanRepository).findAllByBorrowerIdFetchBookAndOwner(3L);
    }

    @Test
    void selection_shouldReturnFirstBookWhenOwnersHaveSameBorrowedCount() {
        LoanableBook book1 = mock(LoanableBook.class);
        LoanableBook book2 = mock(LoanableBook.class);

        when(book1.getOwner()).thenReturn(mock(User.class));
        when(book2.getOwner()).thenReturn(mock(User.class));

        when(book1.getOwner().getId()).thenReturn(1L);
        when(book2.getOwner().getId()).thenReturn(2L);

        List<LoanableBook> books = List.of(book1, book2);

        when(loanRepository.findAllByBorrowerIdFetchBookAndOwner(1L)).thenReturn(List.of(mock(Loan.class)));
        when(loanRepository.findAllByBorrowerIdFetchBookAndOwner(2L)).thenReturn(List.of(mock(Loan.class)));

        Optional<LoanableBook> result = strategy.selection(books);

        assertTrue(result.isPresent());
        assertEquals(book1, result.get());
    }
}