package fr.uge.booqin.controller.book;

import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.hibernate.entity.book.LoanableBook;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.service.book.LoanableBookService;
import fr.uge.booqin.service.user.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static fr.uge.booqin.utils.MockBookUtils.fromName;
import static fr.uge.booqin.utils.MockUserUtils.withUsername;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class LoanControllerTest {

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private LoanableBookService loanableBookService;

    @MockitoBean
    private HttpServletRequest request;

    @Autowired
    private LoanController loanController;

    @Autowired
    private MockMvc mockMvc;

    private final User user = withUsername("toto");
    private final Book book = fromName("Super Book");
    private final LoanableBook loanableBook = new LoanableBook(book, user);
    private final Page<LoanableBook> page = new PageImpl<>(List.of(loanableBook), PageRequest.of(0, 10), 1);

    @Test
    public void testGetToLendCollectionViewReturned() throws Exception {
        when(userService.findByUsername(user.getUsername())).thenReturn(Optional.of(user));
        when(loanableBookService.fetchToLendCollection(eq(user), eq(0), eq(10))).thenReturn(page);

        mockMvc.perform(get("/my-collections/to-lend")
                        .with(user(user)))
                .andExpect(status().isOk())
                .andExpect(view().name("collection/collection-book-status"))
                .andExpect(model().attributeExists("loanableBooksPage"))
                .andExpect(model().attribute("isOwner", true));
    }

    @Test
    public void testGetBorrowedCollectionViewReturned() throws Exception {
        when(userService.findByUsername(user.getUsername())).thenReturn(Optional.of(user));
        when(loanableBookService.fetchBorrowedCollection(eq(user), eq(0), eq(10))).thenReturn(page);

        mockMvc.perform(get("/my-collections/borrowed")
                        .with(user(user)))
                .andExpect(status().isOk())
                .andExpect(view().name("collection/collection-book-status"))
                .andExpect(model().attributeExists("loanableBooksPage"))
                .andExpect(model().attribute("isOwner", false));
    }

    @Test
    public void testGetToLendCollectionRedirectIfPageOutOfBounds() throws Exception {
        var emptyPage = new PageImpl<>(List.<LoanableBook>of(), PageRequest.of(1, 10), 10);
        when(userService.findByUsername(user.getUsername())).thenReturn(Optional.of(user));
        when(loanableBookService.fetchToLendCollection(eq(user), eq(999), anyInt())).thenReturn(emptyPage);

        mockMvc.perform(get("/my-collections/to-lend?page=999&size=10")
                        .with(user(user)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/my-collections/to-lend?page=0&size=10"));
    }

    @Test
    public void testGetBorrowedCollectionRedirectIfPageOutOfBounds() throws Exception {
        var emptyPage = new PageImpl<>(List.<LoanableBook>of(), PageRequest.of(1, 10), 10);
        when(userService.findByUsername(user.getUsername())).thenReturn(Optional.of(user));
        when(loanableBookService.fetchBorrowedCollection(eq(user), eq(999), anyInt())).thenReturn(emptyPage);

        mockMvc.perform(get("/my-collections/borrowed?page=999&size=10")
                        .with(user(user)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/my-collections/borrowed?page=0&size=10"));
    }

    @Test
    public void testGetToLendCollectionUserNotFound() throws Exception {
        when(userService.findByUsername("xXD4rkS4suk3Du77Xx")).thenReturn(Optional.empty());

        mockMvc.perform(get("/my-collections/to-lend")
                        .with(user("xXD4rkS4suk3Du77Xx").password("motdepasse")))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    public void testGetToLendCollectionPrincipalNull() throws Exception {
        mockMvc.perform(get("/my-collections/to-lend"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    public void testDeleteLoanableBookSuccess() throws Exception {
        when(loanableBookService.removeLoanableBook(user.getUsername(), 1L)).thenReturn(true);

        mockMvc.perform(post("/loans/delete/1")
                        .with(user(user.getUsername()).password(user.getPassword())))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/my-collections/to-lend"));
    }

    @Test
    public void testDeleteLoanableBookForbidden() throws Exception {
        when(loanableBookService.removeLoanableBook(user.getUsername(), 1L)).thenReturn(false);

        mockMvc.perform(post("/loans/delete/1")
                        .with(user(user.getUsername()).password(user.getPassword())))
                .andExpect(status().isForbidden());
    }

    @Test
    public void testUpdateLoanableBookStatusSuccess() throws Exception {
        when(loanableBookService.updateLoanableBookStatus(user.getUsername(), 1L)).thenReturn(true);
        when(request.getHeader("Referer")).thenReturn("/my-collections/to-lend");

        mockMvc.perform(post("/loans/update-status/1")
                        .with(user(user.getUsername()).password(user.getPassword()))
                        .header("Referer", "/my-collections/to-lend"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/my-collections/to-lend"));
    }

    @Test
    public void testUpdateLoanableBookStatusForbidden() throws Exception {
        when(loanableBookService.updateLoanableBookStatus(user.getUsername(), 1L)).thenReturn(false);

        mockMvc.perform(post("/loans/update-status/1")
                .with(user(user.getUsername()).password(user.getPassword())))
                .andExpect(status().isForbidden());
    }
}
