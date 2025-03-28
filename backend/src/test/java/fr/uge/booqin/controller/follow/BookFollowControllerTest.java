package fr.uge.booqin.controller.follow;

import fr.uge.booqin.service.follow.BookFollowService;
import fr.uge.booqin.service.user.UserService;
import fr.uge.booqin.utils.MockUserUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class BookFollowControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BookFollowService bookFollowService;

    @MockitoBean
    private UserService userService;

    @Test
    void subscribe_shouldRedirectToReferer() throws Exception {
        var user = MockUserUtils.withUsername("Lionel");
        when(userService.findByUsername(anyString())).thenReturn(Optional.of(user));
        when(bookFollowService.subscribeOrUnsubscribeToBook(any(), anyLong())).thenReturn(true);

        mockMvc.perform(post("/subscribeBook")
                        .with(user(MockUserUtils.withUserRole()))
                        .param("bookId", "1")
                        .header("Referer", "http://localhost/somePage"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("http://localhost/somePage"));

        verify(bookFollowService).subscribeOrUnsubscribeToBook(any(), anyLong());
    }

    @Test
    void subscribe_shouldRedirectToLoginWhenNotAuthenticated() throws Exception {
        mockMvc.perform(post("/subscribeBook")
                        .param("bookId", "1"))
                .andExpect(status().is3xxRedirection());
    }
}
