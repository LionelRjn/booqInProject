package fr.uge.booqin.service.book;

import static org.junit.jupiter.api.Assertions.*;

import java.util.*;

import fr.uge.booqin.hibernate.entity.book.Author;
import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.repository.book.AuthorRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import org.springframework.dao.OptimisticLockingFailureException;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class AuthorServiceTest {

    @MockitoBean
    private AuthorRepository authorRepository;

    @MockitoBean
    private AuthorServiceWithFailure authorServiceWithFailure;

    @Autowired
    private AuthorService authorService;

    private final String authorName = "J.K. Rowling";
    private final Book book;
    private final List<Book> books;
    private final BookCollection bookCollection = new BookCollection("J.K. Rowling books", true, null, new HashSet<>());

    public AuthorServiceTest() {
        var book = new Book();
        book.setId(1L);
        this.book = book;
        bookCollection.addBook(book);

        var book2 = new Book();
        book2.setId(2L);
        var book3 = new Book();
        book3.setId(3L);
        this.books = List.of(book2, book3);
    }

    @Test
    public void findByNameIgnoreCaseShouldReturnAuthorWhenExists() {
        var author = new Author(authorName);
        when(authorRepository.findByNameIgnoreCase(authorName)).thenReturn(Optional.of(author));

        var result = authorService.findByNameIgnoreCase(authorName);
        assertTrue(result.isPresent());
        assertEquals(authorName, result.get().getName());
    }

    @Test
    public void findByNameIgnoreCaseShouldReturnEmptyWhenNotExists() {
        when(authorRepository.findByNameIgnoreCase(authorName)).thenReturn(Optional.empty());

        var result = authorService.findByNameIgnoreCase(authorName);
        assertTrue(result.isEmpty());
    }

    @Test
    public void findAuthorCollectionIdShouldReturnCollectionIdWhenExists() {
        when(authorRepository.findAuthorCollectionId(authorName)).thenReturn(Optional.of(123L));

        var result = authorService.findAuthorCollectionId(authorName);
        assertTrue(result.isPresent());
        assertEquals(123L, result.get());
    }

    @Test
    public void findAuthorCollectionIdShouldReturnEmptyWhenNotExists() {
        when(authorRepository.findAuthorCollectionId(authorName)).thenReturn(Optional.empty());

        var result = authorService.findAuthorCollectionId(authorName);
        assertTrue(result.isEmpty());
    }

    @Test
    public void insertBookInAuthorCollectionShouldReturnCollectionOnSuccess() {
        when(authorServiceWithFailure.insertBookInAuthorCollection(authorName, book)).thenReturn(bookCollection);

        var result = authorService.insertBookInAuthorCollection(authorName, book);
        assertNotNull(result);
        assertEquals(1, result.getBooks().size());
    }

    @Test
    public void insertBookInAuthorCollectionShouldRetryOnOptimisticLockingFailure() {
        when(authorServiceWithFailure.insertBookInAuthorCollection(authorName, book))
                .thenThrow(new OptimisticLockingFailureException("Lock issue"))
                .thenReturn(bookCollection);

        var result = authorService.insertBookInAuthorCollection(authorName, book);
        assertNotNull(result);
        assertEquals(1, result.getBooks().size());
        verify(authorServiceWithFailure, times(2)).insertBookInAuthorCollection(authorName, book);
    }

    @Test
    public void insertBooksInAuthorCollectionShouldReturnCollectionOnSuccess() {
        when(authorServiceWithFailure.insertBooksInAuthorCollection(authorName, books)).thenReturn(bookCollection);

        var result = authorService.insertBooksInAuthorCollection(authorName, books);
        assertNotNull(result);
    }

    @Test
    public void insertBooksInAuthorCollectionShouldRetryOnOptimisticLockingFailure() {
        when(authorServiceWithFailure.insertBooksInAuthorCollection(authorName, books))
                .thenThrow(new OptimisticLockingFailureException("Lock issue"))
                .thenReturn(bookCollection);

        var result = authorService.insertBooksInAuthorCollection(authorName, books);
        assertNotNull(result);
        verify(authorServiceWithFailure, times(2)).insertBooksInAuthorCollection(authorName, books);
    }
}
