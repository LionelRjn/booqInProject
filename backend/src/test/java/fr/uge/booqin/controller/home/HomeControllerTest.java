package fr.uge.booqin.controller.home;

import fr.uge.booqin.model.search.*;
import fr.uge.booqin.service.search.AdminSearchStrategy;
import fr.uge.booqin.service.search.DefaultSearchStrategy;
import fr.uge.booqin.service.search.SearchStrategyFactory;
import fr.uge.booqin.utils.MockBookUtils;
import fr.uge.booqin.utils.MockCollectionUtils;
import fr.uge.booqin.utils.MockUserUtils;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Set;
import java.util.stream.Stream;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class HomeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @InjectMocks
    private HomeController homeController;

    @Mock
    private SearchStrategyFactory searchStrategyFactory;

    @Mock
    private AdminSearchStrategy adminSearchStrategy;

    @Mock
    private DefaultSearchStrategy defaultSearchStrategy;


    @Test
    public void testHome() throws Exception {
        mockMvc.perform(get("/home"))
                .andExpect(status().isOk())
                .andExpect(view().name("home"));
    }

    @Test
    public void testSearchBarResult_withValidInput_forUserRole() throws Exception {
        Search search = new Search("book", SearchCriteria.ALL);
        var book = MockBookUtils.buildMockBook("Harry Potter", "J.K Rowling", "Harry potter book", Set.of());
        var book2 = MockBookUtils.buildMockBook("Harry Potter 2", "J.K Rowling", "Harry potter 2 book", Set.of());
        var books = Stream.of(book, book2).map(BookSearchDTO::from).toList();

        var col = MockCollectionUtils.publicCollectionWithTitle("Yann public Collection");
        var col2 = MockCollectionUtils.publicCollectionWithTitle("Sami public Collection");
        var cols = Stream.of(col, col2).map(BookCollectionSearchDTO::from).toList();

        var user1 = MockUserUtils.withUsername("yann");
        var user2 = MockUserUtils.withUsername("sami");
        var users = Stream.of(user1, user2).map(UserSearchDTO::from).toList();

        when(searchStrategyFactory.getStrategy(any())).thenReturn(defaultSearchStrategy);
        when(defaultSearchStrategy.search(any())).thenReturn(new SearchResult(books, cols, users));

        mockMvc.perform(post("/search-result")
                        .with(user(MockUserUtils.withUserRole()))
                        .flashAttr("search", search))
                .andExpect(status().isOk())
                .andExpect(view().name("home"))
                .andExpect(model().attributeExists("books"))
                .andExpect(model().attributeExists("collections"))
                .andExpect(model().attributeExists("users"));
    }

    @Test
    public void testSearchBarResult_withValidInput_forAdminRole() throws Exception {
        Search search = new Search("book", SearchCriteria.ALL);
        var book = MockBookUtils.buildMockBook("Harry Potter", "J.K Rowling", "Harry potter book", Set.of());
        var book2 = MockBookUtils.buildMockBook("Harry Potter 2", "J.K Rowling", "Harry potter 2 book", Set.of());
        var books = Stream.of(book, book2).map(BookSearchDTO::from).toList();

        var col = MockCollectionUtils.publicCollectionWithTitle("Yann public Collection");
        var col2 = MockCollectionUtils.privateCollectionWithTitle("Sami private Collection");
        var cols = Stream.of(col, col2).map(BookCollectionSearchDTO::from).toList();

        var user1 = MockUserUtils.withUsername("yann");
        var user2 = MockUserUtils.withUsername("sami");
        var users = Stream.of(user1, user2).map(UserSearchDTO::from).toList();

        when(searchStrategyFactory.getStrategy(any())).thenReturn(adminSearchStrategy);
        when(adminSearchStrategy.search(any())).thenReturn(new SearchResult(books, cols, users));

        mockMvc.perform(post("/search-result")
                        .with(user(MockUserUtils.withAdminRole()))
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
                        .with(user(MockUserUtils.withUserRole()))
                        .flashAttr("search", invalidSearch))
                .andExpect(status().isOk())
                .andExpect(view().name("home"))
                .andExpect(model().attributeHasFieldErrors("search", "content"));
        verifyNoInteractions(searchStrategyFactory);
        verifyNoInteractions(adminSearchStrategy);
        verifyNoInteractions(defaultSearchStrategy);
    }
}
