package fr.uge.booqin.rest.follow;

import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.service.follow.BookFollowService;
import fr.uge.booqin.service.user.UserService;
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

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class BookFollowRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BookFollowService bookFollowService;

    @MockitoBean
    private UserService userService;

    @Test
    void subscribe_shouldReturnSuccessMessage() throws Exception {
        User user = MockUserUtils.withUsername("Lionel");

        when(userService.findByUsername(anyString())).thenReturn(Optional.of(user));
        when(bookFollowService.subscribeOrUnsubscribeToBook(any(), anyLong())).thenReturn(true);

        mockMvc.perform(post("/api/v1/subscribeBook")
                        .param("bookId", "1")
                        .with(user(MockUserUtils.withUserRole()))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Unsubscribed successfully"));
    }

    @Test
    void subscribe_shouldReturnUnauthorizedWhenNotAuthenticated() throws Exception {
        mockMvc.perform(post("/api/v1/subscribeBook")
                        .param("bookId", "1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void subscribe_shouldThrowWhenUserNotFound() throws Exception {
        when(userService.findByUsername(anyString())).thenThrow(new UsernameNotFoundException("User not found"));

        mockMvc.perform(post("/api/v1/subscribeBook")
                        .with(user(MockUserUtils.withUserRole()))
                        .param("bookId", "1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void subscribe_shouldReturnSubscribedMessage() throws Exception {
        User user = MockUserUtils.withUsername("Lionel");

        when(userService.findByUsername(anyString())).thenReturn(Optional.of(user));
        when(bookFollowService.subscribeOrUnsubscribeToBook(any(), anyLong())).thenReturn(false);

        mockMvc.perform(post("/api/v1/subscribeBook")
                        .with(user(MockUserUtils.withUserRole()))
                        .param("bookId", "1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Subscribed successfully"));
    }

    @Test
    void subscribe_shouldCallServicesWithCorrectParameters() throws Exception {
        User user = MockUserUtils.withUsername("Lionel");

        when(userService.findByUsername(anyString())).thenReturn(Optional.of(user));
        when(bookFollowService.subscribeOrUnsubscribeToBook(any(), anyLong())).thenReturn(false);

        mockMvc.perform(post("/api/v1/subscribeBook")
                .with(user(MockUserUtils.withUserRole()))
                .param("bookId", "1")
                .contentType(MediaType.APPLICATION_JSON));

        verify(userService).findByUsername(anyString());
        verify(bookFollowService).subscribeOrUnsubscribeToBook(any(), anyLong());
    }

    @Test
    void subscribe_shouldReturnBadRequestWhenMissingBookId() throws Exception {
        mockMvc.perform(post("/api/v1/subscribeBook")
                        .with(user(MockUserUtils.withUserRole()))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }
}
