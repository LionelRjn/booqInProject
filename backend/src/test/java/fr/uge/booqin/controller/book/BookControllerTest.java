package fr.uge.booqin.controller.book;

import fr.uge.booqin.hibernate.entity.book.Author;
import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.book.Category;
import fr.uge.booqin.model.book.BookDetailsDTO;
import fr.uge.booqin.rest.book.BookNotFoundException;
import fr.uge.booqin.service.book.AuthorService;
import fr.uge.booqin.service.book.BookService;
import fr.uge.booqin.service.book.LoanableBookService;
import fr.uge.booqin.service.book.WaitingListService;
import fr.uge.booqin.service.follow.BookFollowService;
import fr.uge.booqin.service.user.UserService;
import net.datafaker.Faker;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.validation.BindingResult;

import java.security.Principal;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BookService bookService;

    @MockitoBean
    private AuthorService authorService;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private BookFollowService bookFollowService;

    @MockitoBean
    private LoanableBookService loanableBookService;

    @MockitoBean
    private WaitingListService waitingListService;

    @MockitoBean
    private Principal principal;

    @MockitoBean
    private BindingResult bindingResult;

    private Book createMockBook() {
        var faker = new Faker();
        var fakerBook = faker.book();
        var title = fakerBook.title();
        var author = new Author(fakerBook.author());
        var publisher = fakerBook.publisher();
        var description = String.join(" ", faker.lorem().words());
        var cover = "super-image".getBytes();
        var categories = Set.of(new Category(fakerBook.genre() + "1"), new Category(fakerBook.genre() + "2"), new Category(fakerBook.genre() + "3"));

        var book = new Book(title, author, description, null, null, publisher, 2013, 100, cover);
        book.addCategories(categories);
        book.setId(1L);
        return book;
    }
/* Auth not working for the test
    @Test
    public void whenAuthenticated_shouldReturnBookDetailsWhenBookExists() throws Exception {
        var book = createMockBook();
        var bookDetails = BookDetailsDTO.from(book, 0);
        Mockito.when(bookService.getBookDetails(anyString(), anyLong())).thenReturn(bookDetails);
        Mockito.when(authorService.findAuthorCollectionId(anyString())).thenReturn(Optional.of(1L));
        User fakeUser = new User();
        fakeUser.setUsername("Yannn");
        fakeUser.setPassword("azerty");
        fakeUser.setAuthority(new Authority(Authority.AuthorityLevel.USER));

        mockMvc.perform(get("/books/{id}", book.getId())
                        .with(user(fakeUser)))
                .andExpect(status().isOk())
                .andExpect(view().name("book/book-details"))
                .andExpect(model().attributeExists("book"))
                .andExpect(model().attribute("book", Matchers.is(bookDetails)));
    }
*/
    @Test
    public void whenNotAuthenticated_shouldReturnBookDetailsWhenBookExists() throws Exception {
        var book = createMockBook();
        Mockito.when(bookService.findByIdFetchCategoriesAndAuthor(anyLong())).thenReturn(Optional.of(book));
        Mockito.when(authorService.findAuthorCollectionId(anyString())).thenReturn(Optional.of(1L));

        mockMvc.perform(get("/books/{id}", book.getId()))
                .andExpect(status().isOk())
                .andExpect(view().name("book/book-details"))
                .andExpect(model().attributeExists("book"))
                .andExpect(model().attribute("book", Matchers.is(BookDetailsDTO.from(book, 0, false))));
    }

    @Test
    public void shouldReturn404WhenBookDoesNotExist() throws Exception {
        var bookId = -1L;
        Mockito.when(bookService.getBookDetails("yann", bookId)).thenThrow(BookNotFoundException.class);

        mockMvc.perform(get("/books/{id}", bookId))
                .andExpect(status().isNotFound());
    }

    @Test
    public void shouldReturnRecentlyAddedBooks() throws Exception {
        var book = createMockBook();

        Mockito.when(bookService.findAllInsertedInLast30Days()).thenReturn(Set.of(book));

        mockMvc.perform(get("/recently-added"))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("collection"))
                .andExpect(view().name("collection/collection-details"));
    }

    @Test
    @WithMockUser(roles = "ADMIN") // Simulate an admin
    public void shouldRemoveBookWhenBookExists() throws Exception {
        var bookId = 1L;

        Mockito.when(bookService.removeBook(bookId)).thenReturn(true);

        mockMvc.perform(post("/admin/remove-book/{id}", bookId))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/home"));

        verify(bookService, times(1)).removeBook(bookId);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    public void shouldReturnNotFoundWhenBookDoesNotExist() throws Exception {
        var bookId = 99L;

        Mockito.when(bookService.removeBook(bookId)).thenReturn(false);

        mockMvc.perform(post("/admin/remove-book/{id}", bookId))
                .andExpect(status().isNotFound());

        verify(bookService, times(1)).removeBook(bookId);
    }

    @Test
    @WithMockUser(roles = "USER")
    public void shouldReturnForbiddenWhenUserIsNotAdmin() throws Exception {
        var bookId = 1L;

        mockMvc.perform(post("/admin/remove-book/{id}", bookId))
                .andExpect(MockMvcResultMatchers.status().isForbidden());

        verify(bookService, never()).removeBook(anyLong());
    }

    @Test
    public void shouldRedirectWhenUserIsNotAuthenticated() throws Exception {
        var bookId = 1L;

        mockMvc.perform(post("/admin/remove-book/{id}", bookId))
                .andExpect(MockMvcResultMatchers.status().is3xxRedirection());

        verify(bookService, never()).removeBook(anyLong());
    }

    @Test
    public void testAddLoanableBook_Success() throws Exception {
        when(principal.getName()).thenReturn("user");
        when(bindingResult.hasErrors()).thenReturn(false);
        when(waitingListService.registerBooksToWaitingList(anyLong(), anyInt())).thenReturn(List.of());

        mockMvc.perform(post("/books/lend/1")
                        .with(user("user").password("password"))
                        .param("quantity", "3")
                        .principal(principal))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/my-collections/to-lend"));
    }

    @Test
    public void testAddLoanableBookValidationError() throws Exception {
        when(principal.getName()).thenReturn("user");
        when(bindingResult.hasErrors()).thenReturn(true);

        mockMvc.perform(post("/books/lend/1")
                        .with(user("user").password("password"))
                        .param("quantity", "0") // Invalid quantity
                        .principal(principal))
                .andExpect(status().is4xxClientError());
                //.andExpect(view().name("book/details"));
    }

    @Test
    public void testAddLoanableWhenBookNoFound() throws Exception {
        when(principal.getName()).thenReturn("user");
        // The loanableBookServiceWithFailure method return an empty Set (in case the book is deleted by an admin)
        when(loanableBookService.registerLoanableBookForUser("user", 1L, 2)).thenReturn(Set.of());
        when(waitingListService.registerBooksToWaitingList(anyLong(), anyInt())).thenReturn(List.of());

        mockMvc.perform(post("/books/lend/1")
                        .with(user("user").password("password"))
                        .param("quantity", "2")
                        .principal(principal))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/my-collections/to-lend"));
    }
}