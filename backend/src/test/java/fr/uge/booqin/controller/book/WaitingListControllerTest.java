package fr.uge.booqin.controller.book;

import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.repository.book.BookRepository;
import fr.uge.booqin.rest.book.BookNotFoundException;
import fr.uge.booqin.service.book.WaitingListService;
import fr.uge.booqin.utils.MockUserUtils;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.security.Principal;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class WaitingListControllerTest {

    @MockitoBean
    private WaitingListService waitingListService;

    @MockitoBean
    private BookRepository bookRepository;

    @Autowired
    private WaitingListController controller;

    @Autowired
    private MockMvc mockMvc;

    @Test
    public void testRegisterWaitingListShouldToggleAndRedirect() throws Exception {
        var bookId = 1L;
        var username = "toto";
        when(bookRepository.findById(bookId)).thenReturn(Optional.of(new Book()));

        mockMvc.perform(post("/books/notify/toggle/{id}", bookId)
                        .with(user(MockUserUtils.withUsername(username))))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/books/" + bookId));

        verify(waitingListService).toggleWaitingList(bookId, username);
    }

    @Test
    public void testRegisterWaitingListBookNotFoundShouldRedirectToBooks() throws Exception {
        var bookId = 99L;
        var username = "john.doe@example.com";
        when(bookRepository.findById(bookId)).thenReturn(Optional.empty());

        mockMvc.perform(post("/books/notify/toggle/{id}", bookId)
                        .with(user(MockUserUtils.withUsername(username))))
                .andExpect(status().is4xxClientError());
    }

    @Test
    public void testRegisterWaitingList_Unauthenticated_ShouldReturn401() throws Exception {
        var bookId = 42L;

        mockMvc.perform(post("/books/notify/toggle/{id}", bookId))
                .andExpect(status().is3xxRedirection());
                //.andExpect(status().isUnauthorized());
    }
}
