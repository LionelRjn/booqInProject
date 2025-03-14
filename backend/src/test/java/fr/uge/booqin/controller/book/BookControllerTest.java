package fr.uge.booqin.controller.book;

import fr.uge.booqin.hibernate.entity.book.Author;
import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.book.Category;
import fr.uge.booqin.service.book.AuthorService;
import fr.uge.booqin.service.book.BookService;
import net.datafaker.Faker;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.util.Optional;
import java.util.Set;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BookService bookService;

    @MockitoBean
    private AuthorService authorService;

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

    @Test
    public void shouldReturnBookDetailsWhenBookExists() throws Exception {
        var book = createMockBook();

        Mockito.when(bookService.findById(book.getId())).thenReturn(Optional.of(book));
        Mockito.when(authorService.findAuthorCollectionId(book.getAuthor().getName())).thenReturn(Optional.of(1L));

        mockMvc.perform(get("/books/{id}", book.getId()))
                .andExpect(status().isOk())
                .andExpect(view().name("book/book-details"))
                .andExpect(model().attributeExists("book"))
                .andExpect(model().attribute("book", Matchers.hasProperty("title", Matchers.is(book.getTitle()))))
                .andExpect(model().attribute("book", Matchers.hasProperty("author", Matchers.is(book.getAuthor()))))
                .andExpect(model().attribute("book", Matchers.hasProperty("publishedYear", Matchers.is(book.getPublishedYear()))))
                .andExpect(model().attribute("book", Matchers.hasProperty("pagesCount", Matchers.is(book.getPagesCount()))))
                .andExpect(model().attribute("book", Matchers.hasProperty("categories", Matchers.is(book.getCategories()))))
                .andExpect(model().attribute("book", Matchers.hasProperty("description", Matchers.is(book.getDescription()))));
    }

    @Test
    public void shouldReturn404WhenBookDoesNotExist() throws Exception {
        var bookId = -1L;
        Mockito.when(bookService.findById(bookId)).thenReturn(Optional.empty());

        mockMvc.perform(get("/books/{id}", bookId))
                .andExpect(status().isNotFound());
    }

    @Test
    public void shouldAddBase64CoverWhenBookHasCover() throws Exception {
        var book = createMockBook();

        Mockito.when(bookService.findById(book.getId())).thenReturn(Optional.of(book));
        Mockito.when(authorService.findAuthorCollectionId(book.getAuthor().getName())).thenReturn(Optional.of(1L));

        mockMvc.perform(get("/books/{id}", book.getId()))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("coverImage"))
                .andExpect(model().attribute("coverImage", Matchers.startsWith("data:image/jpeg;base64,")));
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
                .andExpect(status().isOk())
                .andExpect(view().name("home"));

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
}