package fr.uge.booqin.controller.home;

import fr.uge.booqin.model.search.Search;
import fr.uge.booqin.model.search.SearchCriteria;
import fr.uge.booqin.service.book.BookService;
import fr.uge.booqin.service.collection.CollectionService;
import fr.uge.booqin.service.user.UserService;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class HomeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Mock
    private UserService userService;

    @Mock
    private BookService bookService;

    @Mock
    private CollectionService collectionService;

    @InjectMocks
    private HomeController homeController;


    @Test
    public void testHome() throws Exception {
        mockMvc.perform(get("/home"))
                .andExpect(status().isOk())
                .andExpect(view().name("home"));
    }

    @Test
    public void testSearchBarResult_withValidInput() throws Exception {
        Search search = new Search("book", SearchCriteria.ALL);

        when(bookService.search(search)).thenReturn(Collections.emptyList());
        when(collectionService.search(search)).thenReturn(Collections.emptyList());
        when(userService.search(search)).thenReturn(Collections.emptyList());

        mockMvc.perform(post("/search-result")
                        .flashAttr("search", search))
                .andExpect(status().isOk())
                .andExpect(view().name("home"))
                .andExpect(model().attributeExists("books"))
                .andExpect(model().attributeExists("collections"))
                .andExpect(model().attributeExists("users"));
    }

    @Test
    public void testSearchBarResult_withValidationErrors() throws Exception {
        Search invalidSearch = new Search("", SearchCriteria.ALL);

        mockMvc.perform(post("/search-result")
                        .flashAttr("search", invalidSearch))
                .andExpect(status().isOk())
                .andExpect(view().name("home"))
                .andExpect(model().attributeHasFieldErrors("search", "content"));
        Mockito.verifyNoInteractions(bookService);
        Mockito.verifyNoInteractions(collectionService);
        Mockito.verifyNoInteractions(userService);
    }
}
