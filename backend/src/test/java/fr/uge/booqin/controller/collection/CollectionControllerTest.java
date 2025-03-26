package fr.uge.booqin.controller.collection;

import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.repository.collection.CollectionRepository;
import fr.uge.booqin.service.collection.CollectionService;
import fr.uge.booqin.service.follow.UserFollowService;
import fr.uge.booqin.service.user.UserService;
import fr.uge.booqin.utils.MockBookUtils;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class CollectionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private UserFollowService userFollowService;

    @MockitoBean
    private CollectionService collectionService;
    @MockitoBean
    private CollectionRepository collectionRepository;

    private BookCollection createMockCollection(String username) {
        var user = new User();
        user.setUsername(username);
        var collection = new BookCollection();
        collection.setId(1L);
        collection.setTitle("My Collection");
        collection.setUser(user);
        return collection;
    }

    @Test
    public void shouldRedirectToLoginWhenNotAuthenticated() throws Exception {
        mockMvc.perform(get("/my-collections"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    public void shouldReturnMyCollectionsWhenAuthenticated() throws Exception {
        var username = "testUser";
        var collections = List.of(new BookCollection());
        var likedCollections = new BookCollection();
        var userFollowedCollection = new ArrayList<>();
        var user = new User();
        user.setCollections(collections);
        user.setLikedCollection(likedCollections);

        Mockito.when(userService.findByUsernameFetchCollections(username))
                .thenReturn(Optional.of(user));

        Mockito.when(userFollowService.findAllFollowedUsersCollections(user))
                .thenReturn(new ArrayList<>());

        mockMvc.perform(get("/my-collections").with(user(username).password("password")))
                .andExpect(status().isOk())
                .andExpect(view().name("collection/my-collections"))
                .andExpect(model().attributeExists("collections"))
                .andExpect(model().attribute("collections", collections))
                .andExpect(model().attributeExists("likedCollection"))
                .andExpect(model().attribute("likedCollection", likedCollections))
                .andExpect(model().attributeExists("userFollowedCollection"))
                .andExpect(model().attribute("userFollowedCollection", userFollowedCollection));
    }

    @Test
    public void shouldReturnNotFoundWhenUserNotExists() throws Exception {
        var username = "testUser";
        Mockito.when(userService.findByUsernameFetchCollections(username))
                .thenReturn(Optional.empty());

        mockMvc.perform(get("/my-collections").with(user(username).password("password")))
                .andExpect(status().isNotFound());
    }

    @Test
    public void shouldRedirectToMyCollectionsWhenCreatingEmptyCollection() throws Exception {
        mockMvc.perform(get("/create-empty-collection").with(user("testUser").password("password")))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/my-collections"))
                .andExpect(flash().attributeExists("newCollection"));
    }

    @Test
    public void shouldProcessEmptyCollectionCreation() throws Exception {
        var username = "testUser";
        var collection = new BookCollection();
        collection.setTitle("New Collection");

        mockMvc.perform(post("/create-empty-collection")
                        .with(user(username).password("password"))
                        .flashAttr("collection", collection))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/my-collections"));
    }

    @Test
    public void shouldReturn404WhenEditingNonExistentCollection() throws Exception {
        Mockito.when(collectionService.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/edit-collection/{id}", 99L).with(user("testUser").password("password")))
                .andExpect(status().isNotFound());
    }

    @Test
    public void shouldReturn404WhenDeletingNonExistentCollection() throws Exception {
        Mockito.when(collectionService.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(post("/delete-collection/{id}", 99L).with(user("testUser").password("password")))
                .andExpect(status().isNotFound());
    }

    @Test
    public void shouldRedirectToMyCollectionsWhenEditingCollectionAndUserIsOwner() throws Exception {
        var username = "testUser";
        var collection = createMockCollection(username);

        Mockito.when(collectionService.findById(collection.getId())).thenReturn(Optional.of(collection));

        mockMvc.perform(get("/edit-collection/{id}", collection.getId()).with(user(username).password("password")))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/my-collections"));
    }

    @Test
    public void shouldDeleteCollectionWhenUserIsOwner() throws Exception {
        var username = "testUser";
        var collection = createMockCollection(username);

        Mockito.when(collectionService.findById(collection.getId())).thenReturn(Optional.of(collection));
        Mockito.doNothing().when(collectionService).delete(collection.getId());

        mockMvc.perform(post("/delete-collection/{id}", collection.getId()).with(user(username).password("password")))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/my-collections"));
    }

    @Test
    public void shouldReturnForbiddenWhenDeletingOthersCollection() throws Exception {
        var collection = createMockCollection("otherUser");

        Mockito.when(collectionService.findById(collection.getId())).thenReturn(Optional.of(collection));

        mockMvc.perform(post("/delete-collection/{id}", collection.getId()).with(user("testUser").password("password")))
                .andExpect(status().isForbidden());
    }

    @Test
    public void shouldReturnForbiddenWhenEditingOthersCollection() throws Exception {
        var collection = createMockCollection("otherUser");

        Mockito.when(collectionService.findById(collection.getId())).thenReturn(Optional.of(collection));

        mockMvc.perform(get("/edit-collection/{id}", collection.getId()).with(user("testUser").password("password")))
                .andExpect(status().isForbidden());
    }

    @Test
    public void shouldRedirectToMyCollectionsWhenCreatingEmptyCollectionWithInvalidForm() throws Exception {
        mockMvc.perform(post("/create-empty-collection")
                        .with(user("testUser").password("password"))
                        .param("description", "A collection without a title"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/my-collections"))
                .andExpect(flash().attributeExists("hasErrors"));
    }

    @Test
    public void shouldRedirectToMyCollectionsWhenEditingCollectionWithInvalidForm() throws Exception {
        mockMvc.perform(post("/edit-collection")
                        .with(user("testUser").password("password"))
                        .param("id", "1")
                        .param("description", "Updated description but missing title"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/my-collections"))
                .andExpect(flash().attributeExists("hasErrors"));
    }

    @Test
    public void shouldReturnAuthorCollection() throws Exception {
        var collection = new BookCollection("George Orwell books", true, "", Set.of(MockBookUtils.fromName("Super Book")));
        Mockito.when(collectionService.findByIdFetchBooksAndUser(1L)).thenReturn(Optional.of(collection));

        mockMvc.perform(get("/collection/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(view().name("collection/collection-details"))
                .andExpect(model().attributeExists("collection"));
    }

    @Test
    public void shouldReturn404WhenNonExistentAuthorCollection() throws Exception {
        mockMvc.perform(get("/collection/{id}", -1L))
                .andExpect(status().isNotFound());
    }
}
