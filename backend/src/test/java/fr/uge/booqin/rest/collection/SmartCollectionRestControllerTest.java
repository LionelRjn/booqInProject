package fr.uge.booqin.rest.collection;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jayway.jsonpath.JsonPath;
import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.hibernate.entity.user.Authority;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.model.collection.SmartCollectionCriteria;
import fr.uge.booqin.model.search.*;
import fr.uge.booqin.rest.search.SearchRestController;
import fr.uge.booqin.service.book.BookService;
import fr.uge.booqin.service.collection.CollectionService;
import fr.uge.booqin.service.user.EmptySearchException;
import fr.uge.booqin.service.user.UserService;
import fr.uge.booqin.utils.MockBookUtils;
import fr.uge.booqin.utils.MockCollectionUtils;
import fr.uge.booqin.utils.MockUserUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Arrays;
import java.util.Collections;
import java.util.Set;

import static org.hamcrest.Matchers.equalTo;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class SmartCollectionRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @InjectMocks
    private SmartCollectionRestController smartCollectionRestController;

    private final ObjectMapper objectMapper = new ObjectMapper();

    // Test for POST /api/v1/smart-collection with valid criteria and authenticated user
    @Test
    public void testCreateSmartCollectionFromCriteria_Success() throws Exception {
        SmartCollectionCriteria criteria = new SmartCollectionCriteria(
                "Java", "Java", "John Doe",  2020, 2010, "Tech Publisher", "Programming"
        );

        BookCollection createdCollection = new BookCollection();
        createdCollection.setId(1L);
        createdCollection.setTitle("My Collection");

        when(userService.createSmartCollection(Mockito.anyString(), Mockito.any())).thenReturn(createdCollection);
        User fakeUser = new User();
        fakeUser.setUsername("Yannn");
        fakeUser.setPassword("azerty");
        fakeUser.setAuthority(new Authority(Authority.AuthorityLevel.USER));

        mockMvc.perform(post("/api/v1/smart-collection")
                        .with(user(fakeUser))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(criteria)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.title").value("My Collection"));
    }

    // Test for POST /api/v1/smart-collection with null criteria
    @Test
    public void testCreateSmartCollectionFromCriteria_NullCriteria() throws Exception {
        mockMvc.perform(post("/api/v1/smart-collection")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    // Test for POST /api/v1/smart-collection with unauthenticated user
    @Test
    public void testCreateSmartCollectionFromCriteria_Unauthenticated() throws Exception {
        SmartCollectionCriteria criteria = new SmartCollectionCriteria("Java collection",
                "Java", "John Doe", 2020, 2010,"Tech Publisher", "Programming"
        );


        mockMvc.perform(post("/api/v1/smart-collection")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(criteria)))
                .andExpect(status().isBadRequest());
    }

    // Test for POST /api/v1/smart-collection when no books match the criteria
    @Test
    public void testCreateSmartCollectionFromCriteria_EmptySearchException() throws Exception {
        SmartCollectionCriteria criteria = new SmartCollectionCriteria("Java collection",
                "Java", "John Doe", 2020, 2010,"Tech Publisher", "Programming"
        );

        when(userService.createSmartCollection(Mockito.anyString(), Mockito.any()))
                .thenThrow(new EmptySearchException("No books correspond to the search"));
        User fakeUser = new User();
        fakeUser.setUsername("Yannn");
        fakeUser.setPassword("azerty");
        fakeUser.setAuthority(new Authority(Authority.AuthorityLevel.USER));

        mockMvc.perform(post("/api/v1/smart-collection")
                        .with(user(fakeUser))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(criteria)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.id").isEmpty())
                .andExpect(jsonPath("$.title").isEmpty());
    }
}
