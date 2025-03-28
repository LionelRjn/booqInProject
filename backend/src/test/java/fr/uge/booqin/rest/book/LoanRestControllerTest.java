package fr.uge.booqin.rest.book;

import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.book.LoanableBook;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.service.book.LoanableBookService;
import fr.uge.booqin.utils.MockBookUtils;
import fr.uge.booqin.utils.MockUserUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import java.util.List;
import java.util.Optional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class LoanRestControllerTest {

    @MockitoBean
    private LoanableBookService loanableBookService;

    @Autowired
    private LoanRestController controller;

    @Autowired
    private MockMvc mockMvc;

    private final User user = MockUserUtils.withUsername("user");
    private final Book book = MockBookUtils.fromName("book");
    private final LoanableBook loanableBook = new LoanableBook(book, user);
    private final Page<LoanableBook> bookPage = new PageImpl<>(List.of(loanableBook), PageRequest.of(0, 10), 1);

    @BeforeEach
    void setUp() {
        book.setId(1L);
        loanableBook.setId(1L);
    }

    @Test
    public void testGetToLendCollectionSuccess() throws Exception {
        when(loanableBookService.fetchToLendCollection(user, 0, 10)).thenReturn(bookPage);

        mockMvc.perform(get("/api/v1/my-collections/to-lend")
                        .with(user(user)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(10));
    }

    @Test
    public void testGetBorrowedCollectionSuccess() throws Exception {
        when(loanableBookService.fetchBorrowedCollection(user, 0, 10)).thenReturn(bookPage);

        mockMvc.perform(get("/api/v1/my-collections/borrowed")
                        .with(user(user)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(10));
    }

    @Test
    public void testUpdateStatusSuccess() throws Exception {
        when(loanableBookService.updateLoanableBookStatus(user.getUsername(), 1L)).thenReturn(true);

        mockMvc.perform(post("/api/v1/loans/update-status/1")
                        .with(user(user)))
                .andExpect(status().isNoContent());
    }

    @Test
    public void testUpdateStatusForbidden() throws Exception {
        when(loanableBookService.updateLoanableBookStatus(user.getUsername(), 1L)).thenReturn(false);

        mockMvc.perform(post("/api/v1/loans/update-status/1")
                        .with(user(user)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    public void testDeleteLoanableBookSuccess() throws Exception {
        when(loanableBookService.removeLoanableBook(user.getUsername(), 1L)).thenReturn(true);

        mockMvc.perform(post("/api/v1/loans/delete/1")
                        .with(user(user)))
                .andExpect(status().isNoContent());
    }

    @Test
    public void testDeleteLoanableBookForbidden() throws Exception {
        when(loanableBookService.removeLoanableBook(user.getUsername(), 1L)).thenReturn(false);

        mockMvc.perform(post("/api/v1/loans/delete/1")
                        .with(user(user)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    public void testGetToLendCollectionPageAndSizeValidation() throws Exception {
        // size < 10 -> validated to 10
        when(loanableBookService.fetchToLendCollection(user, 0, 10)).thenReturn(bookPage);
        mockMvc.perform(get("/api/v1/my-collections/to-lend?page=0&size=5")
                        .with(user(user)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(10));

        // size > 20 -> validated to 20
        var pageWithSize20 = new PageImpl<>(
                List.of(loanableBook),
                PageRequest.of(0, 20),
                1
        );
        when(loanableBookService.fetchToLendCollection(user, 0, 20)).thenReturn(pageWithSize20);
        mockMvc.perform(get("/api/v1/my-collections/to-lend?page=0&size=100")
                        .with(user(user)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(20));

        // page < 0 -> validated to 0
        when(loanableBookService.fetchToLendCollection(user, 0, 10)).thenReturn(bookPage);
        mockMvc.perform(get("/api/v1/my-collections/to-lend?page=-5&size=10")
                        .with(user(user)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(10));
    }

    @Test
    public void testGetBorrowedCollectionPageAndSizeValidation() throws Exception {
        // size < 10 -> validated to 10
        when(loanableBookService.fetchBorrowedCollection(user, 0, 10)).thenReturn(bookPage);
        mockMvc.perform(get("/api/v1/my-collections/borrowed?page=0&size=5")
                        .with(user(user)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(10));

        // size > 20 -> validated to 20
        var pageWithSize20 = new PageImpl<>(
                List.of(loanableBook),
                PageRequest.of(0, 20),
                1
        );
        when(loanableBookService.fetchBorrowedCollection(user, 0, 20)).thenReturn(pageWithSize20);
        mockMvc.perform(get("/api/v1/my-collections/borrowed?page=0&size=100")
                        .with(user(user)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(20));

        // page < 0 -> validated to 0
        when(loanableBookService.fetchBorrowedCollection(user, 0, 10)).thenReturn(bookPage);
        mockMvc.perform(get("/api/v1/my-collections/borrowed?page=-5&size=10")
                        .with(user(user)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(10));
    }
}
