package fr.uge.booqin.rest.search;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jayway.jsonpath.JsonPath;
import fr.uge.booqin.model.book.BookDetailsDTO;
import fr.uge.booqin.model.search.*;
import fr.uge.booqin.service.book.BookService;
import fr.uge.booqin.service.collection.CollectionService;
import fr.uge.booqin.service.search.AdminSearch;
import fr.uge.booqin.service.search.DefaultSearch;
import fr.uge.booqin.service.search.SearchFactory;
import fr.uge.booqin.service.user.UserService;
import fr.uge.booqin.utils.MockBookUtils;
import fr.uge.booqin.utils.MockCollectionUtils;
import fr.uge.booqin.utils.MockUserUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import static org.hamcrest.Matchers.equalTo;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class SearchRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SearchFactory searchFactory;

    @MockitoBean
    private AdminSearch adminSearch;

    @MockitoBean
    private DefaultSearch defaultSearch;

    @Test
    public void testSearch_success() throws Exception {
        var book = MockBookUtils.buildMockBook("Harry Potter", "J.K Rowling", "Harry potter book", Set.of());
        var book2 = MockBookUtils.buildMockBook("Harry Potter 2", "J.K Rowling", "Harry potter 2 book", Set.of());
        var books = Stream.of(book, book2).map(BookSearchDTO::from).toList();

        var col = MockCollectionUtils.publicCollectionWithTitle("Yann public Collection");
        var col2 = MockCollectionUtils.publicCollectionWithTitle("Sami public Collection");
        var cols = Stream.of(col, col2).map(BookCollectionSearchDTO::from).toList();


        var user1 = MockUserUtils.withUsername("yann");
        var user2 = MockUserUtils.withUsername("sami");
        var users = Stream.of(user1, user2).map(UserSearchDTO::from).toList();

        when(searchFactory.getStrategy(any())).thenReturn(defaultSearch);
        when(defaultSearch.search(any())).thenReturn(new SearchResult(books, cols, users));

        mockMvc.perform(post("/api/v1/search")
                        .with(user((MockUserUtils.withUserRole())))
                        .contentType("application/json")
                        .content("{\"content\":\"book title\", \"criteria\": 0}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.books.[0]").value(equalTo(asParsedJson((BookSearchDTO.from(book))))))
                .andExpect(jsonPath("$.books.[1]").value(equalTo(asParsedJson((BookSearchDTO.from(book2))))))
                .andExpect(jsonPath("$.collections.[0]").value(equalTo(asParsedJson((BookCollectionSearchDTO.from(col))))))
                .andExpect(jsonPath("$.collections.[1]").value(equalTo(asParsedJson((BookCollectionSearchDTO.from(col2))))))
                .andExpect(jsonPath("$.users.[0]").value(equalTo(asParsedJson((UserSearchDTO.from(user1))))))
                .andExpect(jsonPath("$.users.[1]").value(equalTo(asParsedJson((UserSearchDTO.from(user2))))));
    }

    // https://stackoverflow.com/questions/53514532/matching-object-in-json-with-jsonpath-in-spring-boot-test
    // Solution by WonkySpecs
    private <T> T asParsedJson(Object obj) throws JsonProcessingException {
        String json = new ObjectMapper().writeValueAsString(obj);
        return JsonPath.read(json, "$");
    }

    @Test
    void testSearch_Unauthorized() throws Exception {
        mockMvc.perform(post("/api/v1/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\":\"book title\", \"criteria\": 0}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testSearch_BadRequest() throws Exception {
        mockMvc.perform(post("/api/v1/search")
                        .with(user(MockUserUtils.withUserRole()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testSearch_AdminStrategy() throws Exception {
        var book = MockBookUtils.buildMockBook("Harry Potter", "J.K Rowling", "Harry potter book", Set.of());
        var book2 = MockBookUtils.buildMockBook("Harry Potter 2", "J.K Rowling", "Harry potter 2 book", Set.of());
        var books = Stream.of(book, book2).map(BookSearchDTO::from).toList();

        var col = MockCollectionUtils.publicCollectionWithTitle("Yann public Collection");
        var col2 = MockCollectionUtils.privateCollectionWithTitle("Sami private Collection");
        var cols = Stream.of(col, col2).map(BookCollectionSearchDTO::from).toList();

        var user1 = MockUserUtils.withUsername("yann");
        var user2 = MockUserUtils.withUsername("sami");
        var users = Stream.of(user1, user2).map(UserSearchDTO::from).toList();

        when(searchFactory.getStrategy(any())).thenReturn(adminSearch);
        when(adminSearch.search(any())).thenReturn(new SearchResult(books, cols, users));

        mockMvc.perform(post("/api/v1/search")
                        .with(user((MockUserUtils.withAdminRole())))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\":\"book title\", \"criteria\": 0}"))
                .andExpect(status().isOk());
    }
}
