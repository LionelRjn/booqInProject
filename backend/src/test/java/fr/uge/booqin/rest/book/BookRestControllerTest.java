package fr.uge.booqin.rest.book;

import fr.uge.booqin.model.book.AuthorDetailsDTO;
import fr.uge.booqin.model.book.BookDetailsDTO;
import fr.uge.booqin.model.book.CategoryDetailsDTO;
import fr.uge.booqin.service.book.BookService;
import fr.uge.booqin.utils.MockBookUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Optional;
import java.util.Set;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@SpringBootTest
@AutoConfigureMockMvc
public class BookRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BookService bookService;

    @InjectMocks
    private BookRestController bookRestController;

    @Test
    public void testGetBookById_found() throws Exception {
        var book = MockBookUtils.buildMockBook("Harry Potter", "J.K Rowling", "Harry potter book", Set.of());
        long bookId = 1L;
        book.setId(bookId);
        when(bookService.findById(bookId)).thenReturn(Optional.of(book));

        mockMvc.perform(get("/api/v1/books/{id}", bookId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(bookId))
                .andExpect(jsonPath("$.title").value(book.getTitle()))
                .andExpect(jsonPath("$.author.id").value(book.getAuthor().getId()))
                .andExpect(jsonPath("$.author.name").value(book.getAuthor().getName()))
                .andExpect(jsonPath("$.description").value(book.getDescription()))
                .andExpect(jsonPath("$.isbn").value(book.getIsbn()))
                .andExpect(jsonPath("$.publisher").value(book.getPublisher()))
                .andExpect(jsonPath("$.publishedYear").value(book.getPublishedYear()))
                .andExpect(jsonPath("$.pagesCount").value(book.getPagesCount()))
                .andExpect(jsonPath("$.cover").value(book.getCover()))
                .andExpect(jsonPath("$.categories").isEmpty());
    }

    @Test
    public void testGetBookById_notFound() throws Exception {
        long bookId = 1L;
        when(bookService.findById(bookId)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/books/{id}", bookId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }
}
