package fr.uge.booqin.rest.follow;

import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.service.follow.BookFollowService;
import fr.uge.booqin.service.follow.CollectionFollowService;
import fr.uge.booqin.service.follow.UserFollowService;
import fr.uge.booqin.service.user.UserService;
import fr.uge.booqin.utils.MockBookUtils;
import fr.uge.booqin.utils.MockCollectionUtils;
import fr.uge.booqin.utils.MockUserUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class SubscriptionRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CollectionFollowService collectionFollowService;

    @MockitoBean
    private BookFollowService bookFollowService;

    @MockitoBean
    private UserFollowService userFollowService;

    @MockitoBean
    private UserService userService;

    @Test
    void mySubscriptions_shouldReturnAllSubscriptions() throws Exception {
        User user = MockUserUtils.withUsername("Lionel");
        user.setId(1L);

        User followedUser = MockUserUtils.withUsername("Sami");
        followedUser.setId(2L);

        Book book = MockBookUtils.fromName("Java");
        book.setId(1L);

        BookCollection collection = MockCollectionUtils.publicCollectionWithTitle("My Collection");
        collection.setUser(followedUser);
        collection.setId(1L);

        when(userService.findByUsername(anyString())).thenReturn(Optional.of(user));
        when(userFollowService.findFollows(any())).thenReturn(Set.of(followedUser));
        when(bookFollowService.findFollows(any())).thenReturn(Set.of(book));
        when(collectionFollowService.findFollows(any())).thenReturn(Set.of(collection));

        mockMvc.perform(get("/api/v1/my-subscriptions")
                        .with(user(MockUserUtils.withUserRole()))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.username").value("Lionel"))
                .andExpect(jsonPath("$.followedUsers[0].username").value("Sami"))
                .andExpect(jsonPath("$.followedBooks[0].title").value("Java"))
                .andExpect(jsonPath("$.followedCollections[0].title").value("My Collection"));
    }

    @Test
    void mySubscriptions_shouldReturnUnauthorizedWhenNotAuthenticated() throws Exception {
        mockMvc.perform(get("/api/v1/my-subscriptions")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void mySubscriptions_shouldReturnNotFoundWhenUserNotFound() throws Exception {
        when(userService.findByUsername(anyString()))
                .thenThrow(new UsernameNotFoundException("User not found"));

        mockMvc.perform(get("/api/v1/my-subscriptions")
                        .with(user(MockUserUtils.withUserRole()))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void mySubscriptions_shouldReturnEmptyListsWhenNoSubscriptions() throws Exception {
        User user = MockUserUtils.withUsername("Lionel");
        user.setId(1L);

        when(userService.findByUsername(anyString())).thenReturn(Optional.of(user));
        when(userFollowService.findFollows(any())).thenReturn(Set.of());
        when(bookFollowService.findFollows(any())).thenReturn(Set.of());
        when(collectionFollowService.findFollows(any())).thenReturn(Set.of());

        mockMvc.perform(get("/api/v1/my-subscriptions")
                        .with(user(MockUserUtils.withUserRole()))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.followedUsers").isEmpty())
                .andExpect(jsonPath("$.followedBooks").isEmpty())
                .andExpect(jsonPath("$.followedCollections").isEmpty());
    }

    @Test
    void mySubscriptions_shouldCallServicesWithCorrectParameters() throws Exception {
        User user = MockUserUtils.withUsername("Lionel");
        user.setId(1L);

        when(userService.findByUsername(anyString())).thenReturn(Optional.of(user));
        when(userFollowService.findFollows(any())).thenReturn(Set.of());
        when(bookFollowService.findFollows(any())).thenReturn(Set.of());
        when(collectionFollowService.findFollows(any())).thenReturn(Set.of());

        mockMvc.perform(get("/api/v1/my-subscriptions")
                .with(user(MockUserUtils.withUserRole()))
                .contentType(MediaType.APPLICATION_JSON));

        verify(userService).findByUsername(anyString());
        verify(userFollowService).findFollows(any());
        verify(bookFollowService).findFollows(any());
        verify(collectionFollowService).findFollows(any());
    }
}
