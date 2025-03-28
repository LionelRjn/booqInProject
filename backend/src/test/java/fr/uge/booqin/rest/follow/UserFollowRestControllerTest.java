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

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class UserFollowRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserFollowService userFollowService;

    @MockitoBean
    private UserService userService;

    @Test
    void subscribe_shouldReturnSubscribedMessageWhenNotFollowing() throws Exception {
        User user = MockUserUtils.withUsername("Lionel");

        when(userService.findByUsername(anyString())).thenReturn(Optional.of(user));
        when(userFollowService.subscribeOrUnsubscribeToUser(any(), anyLong())).thenReturn(false);

        mockMvc.perform(post("/api/v1/subscribeUser")
                        .with(user(MockUserUtils.withUserRole()))
                        .param("followedId", "1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Subscribed successfully"));
    }

    @Test
    void subscribe_shouldReturnUnsubscribedMessageWhenAlreadyFollowing() throws Exception {
        User user = MockUserUtils.withUsername("Lionel");

        when(userService.findByUsername(anyString())).thenReturn(Optional.of(user));
        when(userFollowService.subscribeOrUnsubscribeToUser(any(), anyLong())).thenReturn(true);

        mockMvc.perform(post("/api/v1/subscribeUser")
                        .with(user(MockUserUtils.withUserRole()))
                        .param("followedId", "1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Unsubscribed successfully"));
    }

    @Test
    void subscribe_shouldReturnUnauthorizedWhenNotAuthenticated() throws Exception {
        mockMvc.perform(post("/api/v1/subscribeUser")
                        .param("followedId", "1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void subscribe_shouldReturnNotFoundWhenUserNotFound() throws Exception {
        when(userService.findByUsername(anyString()))
                .thenThrow(new UsernameNotFoundException("User not found"));

        mockMvc.perform(post("/api/v1/subscribeUser")
                        .param("followedId", "1")
                        .with(user(MockUserUtils.withUserRole()))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void subscribe_shouldReturnBadRequestWhenMissingFollowedId() throws Exception {
        mockMvc.perform(post("/api/v1/subscribeUser")
                        .with(user(MockUserUtils.withUserRole()))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    void subscribe_shouldCallServicesWithCorrectParameters() throws Exception {
        User user = MockUserUtils.withUsername("Lionel");
        user.setId(1L);

        when(userService.findByUsername(anyString())).thenReturn(Optional.of(user));
        when(userFollowService.subscribeOrUnsubscribeToUser(any(), anyLong())).thenReturn(false);

        mockMvc.perform(post("/api/v1/subscribeUser")
                .param("followedId", "2")
                .with(user(MockUserUtils.withUserRole()))
                .contentType(MediaType.APPLICATION_JSON));

        verify(userService).findByUsername(anyString());
        verify(userFollowService).subscribeOrUnsubscribeToUser(any(), anyLong());
    }
}
