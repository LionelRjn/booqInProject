package fr.uge.booqin.service.follow;

import fr.uge.booqin.hibernate.entity.CompositeKeyUser;
import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.follow.BookFollow;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.repository.follow.BookFollowRepository;
import fr.uge.booqin.rest.book.BookNotFoundException;
import fr.uge.booqin.service.book.BookService;
import fr.uge.booqin.utils.MockBookUtils;
import fr.uge.booqin.utils.MockUserUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class BookFollowServiceTest {

    @Mock
    private BookService bookService;

    @Mock
    private BookFollowRepository bookFollowRepository;

    @InjectMocks
    private BookFollowService bookFollowService;

    private User user;
    private Book book;
    private BookFollow bookFollow;

    @BeforeEach
    void setUp() {
        user = MockUserUtils.withUsername("Lionel");
        user.setId(1L);
        book = MockBookUtils.fromName("Java");
        book.setId(1L);
        bookFollow = new BookFollow(user, book);
    }


    @Test
    void subscribe_shouldSaveBookFollowAndUpdateUser() {
        when(bookFollowRepository.findAllFollowingBooks(user.getUsername())).thenReturn(new ArrayList<>());

        bookFollowService.subscribe(user, book);

        verify(bookFollowRepository).save(any(BookFollow.class));
        verify(bookFollowRepository).findAllFollowingBooks(user.getUsername());
        assertFalse(user.getFollowingBooks().isEmpty());
    }

    @Test
    void unsubscribe_shouldDeleteBookFollowWhenExists() {
        var follows = new ArrayList<BookFollow>();
        follows.add(bookFollow);
        when(bookFollowRepository.findByUserAndEntity(user.getUsername(), book)).thenReturn(bookFollow);
        when(bookFollowRepository.findAllFollowingBooks(user.getUsername())).thenReturn(follows);

        bookFollowService.unsubscribe(user, book);

        verify(bookFollowRepository).deleteById(new CompositeKeyUser(user.getId(), book.getId()));
        verify(bookFollowRepository).findAllFollowingBooks(user.getUsername());
        assertTrue(user.getFollowingBooks().isEmpty());
    }

    @Test
    void unsubscribe_shouldDoNothingWhenFollowDoesNotExist() {
        when(bookFollowRepository.findByUserAndEntity(user.getUsername(), book)).thenReturn(null);
        bookFollowService.unsubscribe(user, book);
        verify(bookFollowRepository, never()).deleteById(any());
    }

    @Test
    void isFollowing_shouldReturnTrueWhenFollowing() {
        when(bookFollowRepository.existsByUserAndEntityId(user, book.getId())).thenReturn(true);
        boolean result = bookFollowService.isFollowing(user, book.getId());
        assertTrue(result);
    }

    @Test
    void findFollows_shouldReturnFollowedBooks() {
        Set<Book> expectedBooks = Set.of(book);
        when(bookFollowRepository.findAllEntityByUser(user.getUsername())).thenReturn(List.copyOf(expectedBooks));
        Set<Book> result = bookFollowService.findFollows(user);
        assertEquals(expectedBooks, result);
    }

    @Test
    void subscribeOrUnsubscribeToBook_shouldSubscribeWhenNotFollowing() {
        when(bookService.findByIdFetchCategoriesAndAuthor(book.getId())).thenReturn(Optional.of(book));
        when(bookFollowRepository.existsByUserAndEntityId(user, book.getId())).thenReturn(false);

        boolean result = bookFollowService.subscribeOrUnsubscribeToBook(user, book.getId());

        assertFalse(result);
        verify(bookFollowRepository).save(any(BookFollow.class));
    }

    @Test
    void subscribeOrUnsubscribeToBook_shouldUnsubscribeWhenAlreadyFollowing() {
        when(bookService.findByIdFetchCategoriesAndAuthor(book.getId())).thenReturn(Optional.of(book));
        when(bookFollowRepository.existsByUserAndEntityId(user, book.getId())).thenReturn(true);
        when(bookFollowRepository.findByUserAndEntity(user.getUsername(), book)).thenReturn(bookFollow);

        boolean result = bookFollowService.subscribeOrUnsubscribeToBook(user, book.getId());

        assertTrue(result);
        verify(bookFollowRepository).deleteById(any(CompositeKeyUser.class));
    }

    @Test
    void subscribeOrUnsubscribeToBook_shouldThrowWhenBookNotFound() {
        when(bookService.findByIdFetchCategoriesAndAuthor(book.getId())).thenReturn(Optional.empty());

        assertThrows(BookNotFoundException.class, () -> {
            bookFollowService.subscribeOrUnsubscribeToBook(user, book.getId());
        });
    }
}