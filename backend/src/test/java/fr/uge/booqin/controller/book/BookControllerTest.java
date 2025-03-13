package fr.uge.booqin.controller.book;

import fr.uge.booqin.hibernate.entity.book.Author;
import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.book.Category;
import fr.uge.booqin.model.book.BookDetailsDTO;
import fr.uge.booqin.rest.book.BookNotFoundException;
import fr.uge.booqin.service.book.AuthorService;
import fr.uge.booqin.service.book.BookService;
import net.datafaker.Faker;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;
import java.util.Set;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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
        var categories = Set.of(new Category(fakerBook.genre()), new Category(fakerBook.genre()), new Category(fakerBook.genre()));

        var book = new Book(title, author, description, null, publisher, 2013, 100, cover, categories);
        book.setId(1L);
        return book;
    }

    @Test
    public void shouldReturnBookDetailsWhenBookExists() throws Exception {
        var book = createMockBook();
        var bookDetails = BookDetailsDTO.from(book, 0);
        Mockito.when(bookService.getBookDetails(book.getId())).thenReturn(bookDetails);
        Mockito.when(authorService.findAuthorCollectionId(book.getAuthor().getName())).thenReturn(Optional.of(1L));

        mockMvc.perform(get("/books/{id}", book.getId()))
                .andExpect(status().isOk())
                .andExpect(view().name("book/book-details"))
                .andExpect(model().attributeExists("book"))
                .andExpect(model().attribute("book", Matchers.is(bookDetails)));
    }

    @Test
    public void shouldReturn404WhenBookDoesNotExist() throws Exception {
        var bookId = -1L;
        Mockito.when(bookService.getBookDetails(bookId)).thenThrow(BookNotFoundException.class);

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
}