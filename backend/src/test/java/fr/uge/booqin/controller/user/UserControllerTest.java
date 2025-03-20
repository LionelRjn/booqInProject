package fr.uge.booqin.controller.user;


import fr.uge.booqin.hibernate.entity.book.Loan;
import fr.uge.booqin.hibernate.entity.book.ShippingLabel;
import fr.uge.booqin.hibernate.entity.user.Address;
import fr.uge.booqin.hibernate.entity.user.Address;
import fr.uge.booqin.hibernate.entity.user.Authority;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.model.book.BorrowingRequestsDetailsDTO;
import fr.uge.booqin.model.book.BorrowingsDetailsDTO;
import fr.uge.booqin.security.JwtService;
import fr.uge.booqin.service.user.UserService;
import fr.uge.booqin.service.user.UserValidationService;
import fr.uge.booqin.utils.MockBookUtils;
import fr.uge.booqin.utils.MockUserUtils;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private UserValidationService userValidationService;

    @MockitoBean
    private JwtService jwtService;

    @InjectMocks
    private UserController userController;

    private User createMockUser() {
        User user = new User();
        user.setId(1L);
        user.setUsername("Yannn");
        user.setEmail("Yannn@gmail.com");
        return user;
    }

    @Test
    public void shouldReturnUserProfileWhenAuthenticated() throws Exception {
        User user = createMockUser();
        user.setActive(true);
        User fakeUser = new User();
        fakeUser.setUsername("Yannn");
        fakeUser.setPassword("azerty");
        fakeUser.setAuthority(new Authority(Authority.AuthorityLevel.USER));
        fakeUser.setAddress(new Address(10, "Rue de Paris", 75000, "Paris", Address.Country.FRANCE));

        when(userService.findByUsername("Yannn")).thenReturn(Optional.of(fakeUser));

        mockMvc.perform(get("/profile")
                        .with(user(fakeUser)))
                .andExpect(status().isOk())
                .andExpect(view().name("user/profile"))
                .andExpect(model().attributeExists("user"))
                .andExpect(model().attribute("user", Matchers.hasProperty("username", Matchers.equalTo(user.getUsername()))));
    }

    @Test
    public void shouldRedirectToLoginWhenNotAuthenticated() throws Exception {
        mockMvc.perform(get("/profile"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    // Test for GET /borrowing-requests with authenticated user
    @Test
    public void testGetBorrowingRequests_AuthenticatedUser() throws Exception {
        User fakeUser = new User();
        fakeUser.setUsername("Yannn");
        fakeUser.setPassword("azerty");
        fakeUser.setAuthority(new Authority(Authority.AuthorityLevel.USER));

        var b1 = (MockBookUtils.buildMockBook("Harry Potter", "Sami", "loremploremp ipsum loremp ipsum loremp ipsum loremp ipsum  ipsum", Set.of()));
        var b2 =( MockBookUtils.buildMockBook("Hunger Games", "Lionel", "Une histoire de fou avec un protagoniste qui s'appelle pas Potter.", Set.of()));
        var b3 =( MockBookUtils.buildMockBook("L'Histoire de France avec un grand H", "Samuel Jackson Jr", "Dans cet ouvrage S. Jackson Jr parle de la naissance de la france.", Set.of()));

        var owner = (MockUserUtils.withUsername("Sami"));
        var borrower = (MockUserUtils.withUsername("Yann"));
        var label = new ShippingLabel(owner, borrower);

        var loan1 = ( new Loan(owner, borrower, b1, LocalDateTime.now(), Loan.PaymentType.CREDIT_CARD, label));
        var loan2 = ( new Loan(owner, borrower, b2, LocalDateTime.now(), Loan.PaymentType.CREDIT_CARD, label));
        var loan3 = ( new Loan(owner, borrower, b3, LocalDateTime.now(), Loan.PaymentType.CREDIT_CARD, label));


        var loans = List.of(loan1, loan2, loan3);
        when(userService.getBorrowingRequests(Mockito.any())).thenReturn(loans);

        mockMvc.perform(get("/borrowing-requests").with(user(fakeUser)))
                .andExpect(status().isOk())
                .andExpect(view().name("user/borrowing-requests"))
                .andExpect(model().attribute("borrowingRequests", loans.stream().map(BorrowingRequestsDetailsDTO::from).toList()));
    }

    // Test for GET /borrowing-requests with unauthenticated user
    @Test
    public void testGetBorrowingRequests_UnauthenticatedUser() throws Exception {
        mockMvc.perform(get("/borrowing-requests"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    // Test for GET /borrowings with authenticated user
    @Test
    public void testGetBorrowings_AuthenticatedUser() throws Exception {
        User fakeUser = new User();
        fakeUser.setUsername("Yannn");
        fakeUser.setPassword("azerty");
        fakeUser.setAuthority(new Authority(Authority.AuthorityLevel.USER));

        var b1 = (MockBookUtils.buildMockBook("Harry Potter", "Sami", "loremploremp ipsum loremp ipsum loremp ipsum loremp ipsum  ipsum", Set.of()));
        var b2 =( MockBookUtils.buildMockBook("Hunger Games", "Lionel", "Une histoire de fou avec un protagoniste qui s'appelle pas Potter.", Set.of()));
        var b3 =( MockBookUtils.buildMockBook("L'Histoire de France avec un grand H", "Samuel Jackson Jr", "Dans cet ouvrage S. Jackson Jr parle de la naissance de la france.", Set.of()));

        var owner = (MockUserUtils.withUsername("Sami"));
        var borrower = (MockUserUtils.withUsername("Yann"));
        var label = new ShippingLabel(owner, borrower);

        var loan1 = ( new Loan(owner, borrower, b1, LocalDateTime.now(), Loan.PaymentType.CREDIT_CARD, label));
        var loan2 = ( new Loan(owner, borrower, b2, LocalDateTime.now(), Loan.PaymentType.CREDIT_CARD, label));
        var loan3 = ( new Loan(owner, borrower, b3, LocalDateTime.now(), Loan.PaymentType.CREDIT_CARD, label));


        var loans = List.of(loan1, loan2, loan3);
        when(userService.getBorrowings(Mockito.any())).thenReturn(loans);

        mockMvc.perform(get("/borrowings").with(user(fakeUser)))
                .andExpect(status().isOk())
                .andExpect(view().name("user/borrowings"))
                .andExpect(model().attribute("borrowings", loans.stream().map(BorrowingsDetailsDTO::from).toList()));
    }

    // Test for GET /borrowings with unauthenticated user
    @Test
    public void testGetBorrowings_UnauthenticatedUser() throws Exception {
        mockMvc.perform(get("/borrowings"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void testGetBorrowing_AuthenticatedUser() throws Exception {
        User fakeUser = new User();
        fakeUser.setUsername("Yannn");
        fakeUser.setPassword("azerty");
        fakeUser.setAuthority(new Authority(Authority.AuthorityLevel.USER));
        var book = MockBookUtils.fromName("Java Programming");
        var owner = MockUserUtils.withUsername("Yann");
        var borrower = MockUserUtils.withUsername("Sami");
        var label = new ShippingLabel(owner, borrower);
        Loan borrowing = new Loan(owner, borrower, book, LocalDateTime.now(),Loan.PaymentType.CREDIT_CARD, label);
        borrowing.setEndDate(LocalDateTime.now().plusDays(1)); // Not finished

        when(userService.getUserBorrowing(anyLong())).thenReturn(borrowing);

        mockMvc.perform(get("/borrowings/{id}", 1L)
                        .with(user(fakeUser)))
                .andExpect(status().isOk())
                .andExpect(view().name("user/borrowing-details"))
                .andExpect(model().attribute("borrowing", borrowing))
                .andExpect(model().attribute("finished", false));
    }

    @Test
    void testGetBorrowing_UnauthenticatedUser() throws Exception {
        mockMvc.perform(get("/borrowings/{id}", 1L))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void testGetBorrowing_FinishedBorrowing() throws Exception {
        User fakeUser = new User();
        fakeUser.setUsername("Yannn");
        fakeUser.setPassword("azerty");
        fakeUser.setAuthority(new Authority(Authority.AuthorityLevel.USER));
        var book = MockBookUtils.fromName("Java Programming");
        var owner = MockUserUtils.withUsername("Yann");
        var borrower = MockUserUtils.withUsername("Sami");
        var label = new ShippingLabel(owner, borrower);
        Loan borrowing = new Loan(owner, borrower, book, LocalDateTime.now(),Loan.PaymentType.CREDIT_CARD, label);
        borrowing.setEndDate(LocalDateTime.now().minusDays(1)); // Finished

        when(userService.getUserBorrowing(anyLong())).thenReturn(borrowing);

        mockMvc.perform(get("/borrowings/{id}", 1L).with(user(fakeUser)))
                .andExpect(status().isOk())
                .andExpect(view().name("user/borrowing-details"))
                .andExpect(model().attribute("borrowing", borrowing))
                .andExpect(model().attribute("finished", true));
    }
}
