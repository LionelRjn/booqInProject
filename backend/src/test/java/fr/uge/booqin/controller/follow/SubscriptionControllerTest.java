package fr.uge.booqin.controller.follow;

import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.service.follow.BookFollowService;
import fr.uge.booqin.service.follow.CollectionFollowService;
import fr.uge.booqin.service.follow.UserFollowService;
import fr.uge.booqin.service.user.UserService;
import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.model.book.BookDetailsDTO;
import fr.uge.booqin.model.collection.CollectionDTO;
import fr.uge.booqin.model.follow.FollowUserDetailsDTO;
import fr.uge.booqin.model.user.UserDetailsDTO;
import fr.uge.booqin.utils.MockBookUtils;
import fr.uge.booqin.utils.MockCollectionUtils;
import fr.uge.booqin.utils.MockUserUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class SubscriptionControllerTest {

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
    void mySubscriptions_shouldReturnViewWithAllSubscriptions() throws Exception {
        User user = MockUserUtils.withUsername("Lionel");
        user.setId(1L);

        User followedUser = MockUserUtils.withUsername("Sami");
        followedUser.setId(2L);

        Book book = MockBookUtils.fromName("Java");

        BookCollection collection = MockCollectionUtils.publicCollectionWithTitle("My Collection");
        collection.setUser(followedUser);
        collection.setId(1L);

        when(userService.findByUsername(anyString())).thenReturn(Optional.of(user));
        when(userFollowService.findFollows(any())).thenReturn(Set.of(followedUser));
        when(bookFollowService.findFollows(any())).thenReturn(Set.of(book));
        when(collectionFollowService.findFollows(any())).thenReturn(Set.of(collection));

        mockMvc.perform(get("/my-subscriptions")
                        .with(user(MockUserUtils.withUserRole())))
                .andExpect(status().isOk())
                .andExpect(view().name("follow/subscriptions"))
                .andExpect(model().attributeExists("user"))
                .andExpect(model().attributeExists("followedUsers"))
                .andExpect(model().attributeExists("followedBooks"))
                .andExpect(model().attributeExists("followedCollections"))
                .andExpect(model().attribute("user", UserDetailsDTO.from(user)))
                .andExpect(model().attribute("followedUsers",
                        List.of(FollowUserDetailsDTO.from(followedUser))))
                .andExpect(model().attribute("followedBooks",
                        List.of(BookDetailsDTO.from(book, 0, false))))
                .andExpect(model().attribute("followedCollections",
                        List.of(CollectionDTO.from(collection))));
    }

    @Test
    void mySubscriptions_shouldRedirectWhenNotAuthenticated() throws Exception {
        mockMvc.perform(get("/my-subscriptions"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    void mySubscriptions_shouldReturnErrorWhenUserNotFound() throws Exception {
        when(userService.findByUsername(anyString())).thenReturn(Optional.empty());

        mockMvc.perform(get("/my-subscriptions")
                        .with(user(MockUserUtils.withUserRole())))
                .andExpect(status().isNotFound());
    }

    @Test
    void mySubscriptions_shouldReturnEmptyListsWhenNoSubscriptions() throws Exception {
        User user = MockUserUtils.withUsername("Lionel");
        user.setId(1L);

        when(userService.findByUsername(anyString())).thenReturn(Optional.of(user));
        when(userFollowService.findFollows(any())).thenReturn(Set.of());
        when(bookFollowService.findFollows(any())).thenReturn(Set.of());
        when(collectionFollowService.findFollows(any())).thenReturn(Set.of());

        mockMvc.perform(get("/my-subscriptions")
                        .with(user(MockUserUtils.withUserRole())))
                .andExpect(status().isOk())
                .andExpect(model().attribute("followedUsers", List.of()))
                .andExpect(model().attribute("followedBooks", List.of()))
                .andExpect(model().attribute("followedCollections", List.of()));
    }

    @Test
    void mySubscriptions_shouldCallServicesWithCorrectParameters() throws Exception {
        User user = MockUserUtils.withUsername("Lionel");
        user.setId(1L);

        when(userService.findByUsername(anyString())).thenReturn(Optional.of(user));
        when(userFollowService.findFollows(any())).thenReturn(Set.of());
        when(bookFollowService.findFollows(any())).thenReturn(Set.of());
        when(collectionFollowService.findFollows(any())).thenReturn(Set.of());

        mockMvc.perform(get("/my-subscriptions")
                .with(user(MockUserUtils.withUserRole())));

        verify(userService).findByUsername(anyString());
        verify(userFollowService).findFollows(any());
        verify(bookFollowService).findFollows(any());
        verify(collectionFollowService).findFollows(any());
    }
}
