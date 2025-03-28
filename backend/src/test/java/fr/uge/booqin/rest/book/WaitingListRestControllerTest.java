package fr.uge.booqin.rest.book;

import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.repository.book.BookRepository;
import fr.uge.booqin.service.book.WaitingListService;
import fr.uge.booqin.utils.MockUserUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.util.Optional;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class WaitingListRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private WaitingListService waitingListService;

    @MockitoBean
    private BookRepository bookRepository;

    @Autowired
    private WaitingListRestController controller;

    @Test
    public void testRegisterWaitingListShouldToggleAndReturn200() throws Exception {
        var bookId = 1L;
        var username = "alice";
        var expectedToggle = true;

        when(bookRepository.findById(bookId)).thenReturn(Optional.of(new Book()));
        when(waitingListService.toggleWaitingList(bookId, username)).thenReturn(expectedToggle);

        mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/books/notify/toggle/{id}", bookId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .with(user(MockUserUtils.withUsername(username))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(true)); // JSON boolean as string


        verify(waitingListService).toggleWaitingList(bookId, username);
    }

    @Test
    public void testRegisterWaitingListBookNotFound_ShouldReturn404() throws Exception {
        var bookId = 99L;
        var username = "bob";

        when(bookRepository.findById(bookId)).thenReturn(Optional.empty());

        mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/books/notify/toggle/{id}", bookId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .with(user(MockUserUtils.withUsername(username))))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testRegisterWaitingList_Unauthenticated_ShouldReturn401() throws Exception {
        var bookId = 42L;

        mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/books/notify/toggle/{id}", bookId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }
}
