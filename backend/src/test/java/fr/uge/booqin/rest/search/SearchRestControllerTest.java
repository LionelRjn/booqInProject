package fr.uge.booqin.rest.search;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jayway.jsonpath.JsonPath;
import fr.uge.booqin.model.book.BookDetailsDTO;
import fr.uge.booqin.model.search.*;
import fr.uge.booqin.service.book.BookService;
import fr.uge.booqin.service.collection.CollectionService;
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
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.hamcrest.Matchers.equalTo;
import static org.mockito.Mockito.when;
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
    private BookService bookService;

    @MockitoBean
    private CollectionService collectionService;

    @MockitoBean
    private UserService userService;

    @InjectMocks
    private SearchRestController searchRestController;

    @Test
    public void testSearch_success() throws Exception {
        Search search = new Search("book title", SearchCriteria.ALL);
        var book = MockBookUtils.buildMockBook("Harry Potter", "J.K Rowling", "Harry potter book", Set.of());
        var book2 = MockBookUtils.buildMockBook("Harry Potter 2", "J.K Rowling", "Harry potter 2 book", Set.of());

        when(bookService.search(search)).thenReturn(Arrays.asList(book, book2));

        var col = MockCollectionUtils.publicCollectionWithTitle("Yann public Collection");
        var col2 = MockCollectionUtils.publicCollectionWithTitle("Sami public Collection");
        when(collectionService.search(search)).thenReturn(Arrays.asList(col, col2));

        var user1 = MockUserUtils.withUsername("yann");
        var user2 = MockUserUtils.withUsername("sami");
        when(userService.search(search)).thenReturn(Arrays.asList(user1, user2));

        mockMvc.perform(post("/api/v1/search")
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
    public void testSearch_noResults() throws Exception {
        Search search = new Search("nonexistent book", SearchCriteria.ALL);

        when(bookService.search(search)).thenReturn(Collections.emptyList());
        when(collectionService.search(search)).thenReturn(Collections.emptyList());
        when(userService.search(search)).thenReturn(Collections.emptyList());
        mockMvc.perform(post("/api/v1/search")
                        .contentType("application/json")
                        .content("{\"content\":\"nonexistent book\", \"criteria\": 0}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.books").isEmpty())
                .andExpect(jsonPath("$.collections").isEmpty())
                .andExpect(jsonPath("$.users").isEmpty());
    }

    @Test
    public void testSearch_badRequest_missingQuery() throws Exception {
        mockMvc.perform(post("/api/v1/search")
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }
}
