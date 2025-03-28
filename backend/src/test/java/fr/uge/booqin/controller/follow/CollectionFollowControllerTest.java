package fr.uge.booqin.controller.follow;

import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.service.collection.CollectionService;
import fr.uge.booqin.service.follow.CollectionFollowService;
import fr.uge.booqin.service.user.UserService;
import fr.uge.booqin.utils.MockCollectionUtils;
import fr.uge.booqin.utils.MockUserUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class CollectionFollowControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CollectionFollowService collectionFollowService;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private CollectionService collectionService;

    @Test
    void subscribe_shouldRedirectToLoginWhenNotAuthenticated() throws Exception {
        mockMvc.perform(post("/subscribeCollection")
                        .param("collectionId", "1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void subscribe_shouldRedirectToRefererWhenSubscribed() throws Exception {
        User user = MockUserUtils.withUsername("Lionel");
        BookCollection collection = MockCollectionUtils.publicCollectionWithTitle("My Collection");
        collection.setId(1L);

        when(userService.findByUsername(anyString())).thenReturn(Optional.of(user));
        when(collectionService.findById(anyLong())).thenReturn(Optional.of(collection));
        when(collectionFollowService.isFollowing(any(), any())).thenReturn(false);

        mockMvc.perform(post("/subscribeCollection")
                        .param("collectionId", "1")
                        .with(user(MockUserUtils.withUserRole()))
                        .header("Referer", "http://localhost/previous"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("http://localhost/previous"));

        verify(collectionFollowService).subscribe(any(), any());
    }

    @Test
    void subscribe_shouldRedirectToRefererWhenUnsubscribed() throws Exception {
        User user = MockUserUtils.withUsername("Lionel");
        BookCollection collection = MockCollectionUtils.publicCollectionWithTitle("My Collection");
        collection.setId(1L);

        when(userService.findByUsername(anyString())).thenReturn(Optional.of(user));
        when(collectionService.findById(anyLong())).thenReturn(Optional.of(collection));
        when(collectionFollowService.isFollowing(any(), any())).thenReturn(true);

        mockMvc.perform(post("/subscribeCollection")
                        .with(user(MockUserUtils.withUserRole()))
                        .param("collectionId", "1")
                        .header("Referer", "http://localhost/previous"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("http://localhost/previous"));

        verify(collectionFollowService).unsubscribe(any(), any());
    }

    @Test
    void subscribe_shouldThrowWhenUserNotFound() throws Exception {
        when(userService.findByUsername(anyString())).thenReturn(Optional.empty());

        mockMvc.perform(post("/subscribeCollection")
                        .param("collectionId", "1")
                        .with(user(MockUserUtils.withUserRole())))
                .andExpect(status().isNotFound());
    }

    @Test
    void subscribe_shouldThrowWhenCollectionNotFound() throws Exception {
        User user = MockUserUtils.withUsername("Lionel");

        when(userService.findByUsername(anyString())).thenReturn(Optional.of(user));
        when(collectionService.findById(anyLong())).thenReturn(Optional.empty());

        mockMvc.perform(post("/subscribeCollection")
                        .param("collectionId", "1")
                        .with(user(MockUserUtils.withUserRole())))
                .andExpect(status().isNotFound());
    }
}
