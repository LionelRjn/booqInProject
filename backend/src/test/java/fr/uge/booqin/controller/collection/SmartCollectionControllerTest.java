package fr.uge.booqin.controller.collection;

import fr.uge.booqin.controller.home.HomeController;
import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.model.collection.SmartCollectionCriteria;
import fr.uge.booqin.model.search.Search;
import fr.uge.booqin.model.search.SearchCriteria;
import fr.uge.booqin.service.book.BookService;
import fr.uge.booqin.service.collection.CollectionService;
import fr.uge.booqin.service.user.EmptySearchException;
import fr.uge.booqin.service.user.UserService;
import fr.uge.booqin.utils.MockUserUtils;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class SmartCollectionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @InjectMocks
    private SmartCollectionController smartCollectionController;

    // Test for GET /smart-collection
    @Test
    public void testSmartCollectionForm() throws Exception {
        mockMvc.perform(get("/smart-collection")
                        .with(user(MockUserUtils.withUserRole())))
                .andExpect(status().isOk())
                .andExpect(view().name("collection/smart-collection-form"))
                .andExpect(model().attributeExists("criteria"));
    }

    // Test for POST /smart-collection with valid criteria
    @Test
    public void testSmartCollectionFormResult_Success() throws Exception {
        String username = "testUser";
        SmartCollectionCriteria criteria = new SmartCollectionCriteria("Java Collection",
                "Java", "John Doe",  2020, 2010,"Tech Publisher", "Programming"
        );
        var collection = new BookCollection();
        collection.setId(10L);
        when(userService.createSmartCollection(Mockito.any(), Mockito.any())).thenReturn(collection);

        mockMvc.perform(post("/smart-collection")
                        .flashAttr("criteria", criteria)
                        .with(user("testUser").password("password")))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/smart-collection"))
                .andExpect(flash().attributeExists("successMessage"));
    }

    // Test for POST /smart-collection with validation errors
    @Test
    public void testSmartCollectionFormResult_ValidationErrors() throws Exception {
        SmartCollectionCriteria criteria = new SmartCollectionCriteria("",
                "", "", null, null, "",""
        );

        mockMvc.perform(post("/smart-collection")
                        .with(user(MockUserUtils.withUserRole()))
                        .flashAttr("criteria", criteria))
                .andExpect(status().isOk())
                .andExpect(view().name("collection/smart-collection-form"))
                .andExpect(model().attributeHasFieldErrors("criteria", "title"));
    }

    // Test for POST /smart-collection when user is not authenticated
    @Test
    public void testSmartCollectionFormResult_Unauthenticated() throws Exception {
        SmartCollectionCriteria criteria = new SmartCollectionCriteria("Java Collection",
                "Java", "John Doe",  2020, 2010,"Tech Publisher", "Programming"
        );

        mockMvc.perform(post("/smart-collection")
                        .flashAttr("criteria", criteria))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    // Test for POST /smart-collection when no books match the criteria
    @Test
    public void testSmartCollectionFormResult_EmptySearchException() throws Exception {
        String username = "testUser";
        SmartCollectionCriteria criteria = new SmartCollectionCriteria(
                "NonExistentTitle", null, null, null, null, null, "My Collection"
        );

        when(userService.createSmartCollection(username, criteria))
                .thenThrow(new EmptySearchException("No books correspond to the search"));

        mockMvc.perform(post("/smart-collection")
                        .flashAttr("criteria", criteria)
                        .with(user("testUser").password("password")))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/smart-collection"))
                .andExpect(flash().attributeExists("errorMessage"));
    }
}
