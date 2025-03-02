//package fr.uge.booqin.rest.collection;
//
//import com.fasterxml.jackson.core.JsonProcessingException;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import com.jayway.jsonpath.JsonPath;
//import fr.uge.booqin.hibernate.entity.collection.BookCollection;
//import fr.uge.booqin.hibernate.entity.user.User;
//import fr.uge.booqin.model.collection.SmartCollectionCriteria;
//import fr.uge.booqin.model.search.*;
//import fr.uge.booqin.rest.search.SearchRestController;
//import fr.uge.booqin.service.book.BookService;
//import fr.uge.booqin.service.collection.CollectionService;
//import fr.uge.booqin.service.user.EmptySearchException;
//import fr.uge.booqin.service.user.UserService;
//import fr.uge.booqin.utils.MockBookUtils;
//import fr.uge.booqin.utils.MockCollectionUtils;
//import fr.uge.booqin.utils.MockUserUtils;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.http.MediaType;
//import org.springframework.security.core.Authentication;
//import org.springframework.security.core.context.SecurityContext;
//import org.springframework.security.core.context.SecurityContextHolder;
//import org.springframework.security.test.context.support.WithMockUser;
//import org.springframework.test.context.bean.override.mockito.MockitoBean;
//import org.springframework.test.web.servlet.MockMvc;
//import org.springframework.test.web.servlet.setup.MockMvcBuilders;
//
//import java.util.Arrays;
//import java.util.Collections;
//import java.util.Set;
//
//import static org.hamcrest.Matchers.equalTo;
//import static org.mockito.Mockito.mock;
//import static org.mockito.Mockito.when;
//import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
//import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
//import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
//
//@SpringBootTest
//@AutoConfigureMockMvc
//@ExtendWith(MockitoExtension.class)
//public class SmartCollectionRestControllerTest {
//
//    @Autowired
//    private MockMvc mockMvc;
//
//    @Mock
//    private UserService userService;
//
//    @InjectMocks
//    private SmartCollectionRestController smartCollectionRestController;
//
//    private ObjectMapper objectMapper = new ObjectMapper();
//
//    // Test for POST /api/v1/smart-collection with valid criteria and authenticated user
//    @Test
//    public void testCreateSmartCollectionFromCriteria_Success() throws Exception {
//        String username = "testUser";
//        SmartCollectionCriteria criteria = new SmartCollectionCriteria(
//                "Java", "Java", "John Doe",  2020, 2010, "Tech Publisher", "Programming"
//        );
//        User user = new User();
//        user.setUsername(username);
//
//        BookCollection createdCollection = new BookCollection();
//        createdCollection.setId(1L);
//        createdCollection.setTitle("My Collection");
//
//        when(userService.createSmartCollection(username, criteria)).thenReturn(createdCollection);
//
//        // Simuler un utilisateur authentifié
//        SecurityContext securityContext = mock(SecurityContext.class);
//        Authentication authentication = mock(Authentication.class);
//        when(securityContext.getAuthentication()).thenReturn(authentication);
//        when(authentication.getPrincipal()).thenReturn(user);
//        SecurityContextHolder.setContext(securityContext);
//
//        mockMvc.perform(post("/api/v1/smart-collection")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(objectMapper.writeValueAsString(criteria)))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.success").value(true))
//                .andExpect(jsonPath("$.collectionId").value(1L))
//                .andExpect(jsonPath("$.collectionTitle").value("My Collection"));
//    }
//
//    // Test for POST /api/v1/smart-collection with null criteria
//    @Test
//    public void testCreateSmartCollectionFromCriteria_NullCriteria() throws Exception {
//        // Act & Assert
//        mockMvc.perform(post("/api/v1/smart-collection")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content("{}"))
//                .andExpect(status().isBadRequest())
//                .andExpect(jsonPath("$.message").value("Criteria is required"));
//    }
//
//    // Test for POST /api/v1/smart-collection with unauthenticated user
//    @Test
//    public void testCreateSmartCollectionFromCriteria_Unauthenticated() throws Exception {
//        SmartCollectionCriteria criteria = new SmartCollectionCriteria("Java collection",
//                "Java", "John Doe", 2020, 2010,"Tech Publisher", "Programming"
//        );
//
//        SecurityContext securityContext = mock(SecurityContext.class);
//        when(securityContext.getAuthentication()).thenReturn(null);
//        SecurityContextHolder.setContext(securityContext);
//        mockMvc.perform(post("/api/v1/smart-collection")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(objectMapper.writeValueAsString(criteria)))
//                .andExpect(status().isBadRequest())
//                .andExpect(jsonPath("$.message").value("Authentication is required"));
//    }
//
//    // Test for POST /api/v1/smart-collection when no books match the criteria
//    @Test
//    public void testCreateSmartCollectionFromCriteria_EmptySearchException() throws Exception {
//        String username = "testUser";
//        SmartCollectionCriteria criteria = new SmartCollectionCriteria("Java collection",
//                "Java", "John Doe", 2020, 2010,"Tech Publisher", "Programming"
//        );
//        User user = new User();
//        user.setUsername(username);
//
//        when(userService.createSmartCollection(username, criteria))
//                .thenThrow(new EmptySearchException("No books correspond to the search"));
//
//        SecurityContext securityContext = mock(SecurityContext.class);
//        Authentication authentication = mock(Authentication.class);
//        when(securityContext.getAuthentication()).thenReturn(authentication);
//        when(authentication.getPrincipal()).thenReturn(user);
//        SecurityContextHolder.setContext(securityContext);
//
//        mockMvc.perform(post("/api/v1/smart-collection")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(objectMapper.writeValueAsString(criteria)))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.success").value(false))
//                .andExpect(jsonPath("$.collectionId").isEmpty())
//                .andExpect(jsonPath("$.collectionTitle").isEmpty());
//    }
//}
