package fr.uge.booqin.rest.user;

import fr.uge.booqin.hibernate.entity.book.Loan;
import fr.uge.booqin.hibernate.entity.book.ShippingLabel;
import fr.uge.booqin.hibernate.entity.user.Address;
import fr.uge.booqin.hibernate.entity.user.Authority;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.security.JwtService;
import fr.uge.booqin.service.user.UserService;
import fr.uge.booqin.service.user.UserValidationService;
import fr.uge.booqin.utils.MockBookUtils;
import fr.uge.booqin.utils.MockUserUtils;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class UserRestControllerTest {

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private UserValidationService userValidationService;

    @MockitoBean
    private JwtService jwtService;

    @InjectMocks
    private UserRestController userRestController;

    @Autowired
    private MockMvc mockMvc;

    // Test for GET /api/v1/profile with authenticated user
    @Test
    public void testGetUserDetails_AuthenticatedUser() throws Exception {
        User fakeUser = new User();
        fakeUser.setUsername("Yannn");
        fakeUser.setPassword("azerty");
        fakeUser.setAuthority(new Authority(Authority.AuthorityLevel.USER));
        fakeUser.setAddress(new Address(10, "Rue de Paris", 75000, "Paris", Address.Country.FRANCE));

        when(userService.findByUsername("Yannn")).thenReturn(Optional.of(fakeUser));

        mockMvc.perform(get("/api/v1/profile").with(user(fakeUser)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value(fakeUser.getUsername()));
    }

    // Test for GET /api/v1/profile with unauthenticated user
    @Test
    public void testGetUserDetails_UnauthenticatedUser() throws Exception {
        mockMvc.perform(get("/api/v1/profile"))
                .andExpect(status().isUnauthorized());
    }

    // Test for GET /api/v1/borrowing-requests with authenticated user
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

        var loan1 = ( new Loan(owner, borrower, b1, Loan.PaymentType.CREDIT_CARD, label));
        var loan2 = ( new Loan(owner, borrower, b2, Loan.PaymentType.CREDIT_CARD, label));
        var loan3 = ( new Loan(owner, borrower, b3, Loan.PaymentType.CREDIT_CARD, label));
        loan1.setId(1L);
        loan2.setId(2L);
        loan3.setId(3L);
        var loans = List.of(loan1, loan2, loan3);
        Mockito.when(userService.getBorrowingRequests(Mockito.anyString())).thenReturn(loans);

        mockMvc.perform(get("/api/v1/borrowing-requests")
                        .with(user(fakeUser)))
                .andExpect(status().isOk());
//                .andExpect(jsonPath("$[0]").value(equalTo(asParsedJson((BorrowingRequestDetailsDTO.from(loan1))))))
//                .andExpect(jsonPath("$[1]").value(equalTo(asParsedJson((BorrowingRequestDetailsDTO.from(loan2))))))
//                .andExpect(jsonPath("$[2]").value(equalTo(asParsedJson((BorrowingRequestDetailsDTO.from(loan3))))));
    }
//
//    // https://stackoverflow.com/questions/53514532/matching-object-in-json-with-jsonpath-in-spring-boot-test
//    // Solution by WonkySpecs
//    private <T> T asParsedJson(Object obj) throws JsonProcessingException {
//        String json = new ObjectMapper().registerModule(new JavaTimeModule()).writeValueAsString(obj);
//        return JsonPath.read(json, "$");
//    }

    // Test for GET /api/v1/borrowing-requests with unauthenticated user
    @Test
    public void testGetBorrowingRequests_UnauthenticatedUser() throws Exception {
        mockMvc.perform(get("/api/v1/borrowing-requests"))
                .andExpect(status().isUnauthorized());
    }


    // Test for GET /api/v1/borrowings with authenticated user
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

        var loan1 = ( new Loan(owner, borrower, b1, Loan.PaymentType.CREDIT_CARD, label));
        var loan2 = ( new Loan(owner, borrower, b2, Loan.PaymentType.CREDIT_CARD, label));
        var loan3 = ( new Loan(owner, borrower, b3, Loan.PaymentType.CREDIT_CARD,label));
        loan1.setId(1L);
        loan2.setId(2L);
        loan3.setId(3L);
        var loans = List.of(loan1, loan2, loan3);
        Mockito.when(userService.getBorrowings(Mockito.anyString())).thenReturn(loans);

        mockMvc.perform(get("/api/v1/borrowings")
                        .with(user(fakeUser)))
                .andExpect(status().isOk());
//                .andExpect(jsonPath("$[0]").value(equalTo(asParsedJson((BorrowingRequestDetailsDTO.from(loan1))))))
//                .andExpect(jsonPath("$[1]").value(equalTo(asParsedJson((BorrowingRequestDetailsDTO.from(loan2))))))
//                .andExpect(jsonPath("$[2]").value(equalTo(asParsedJson((BorrowingRequestDetailsDTO.from(loan3))))));
    }

    // Test for GET /api/v1/borrowings with unauthenticated user
    @Test
    public void testGetBorrowings_UnauthenticatedUser() throws Exception {
        mockMvc.perform(get("/api/v1/borrowings"))
                .andExpect(status().isUnauthorized());
    }
}