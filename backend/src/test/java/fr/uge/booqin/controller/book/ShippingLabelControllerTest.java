package fr.uge.booqin.controller.book;

import fr.uge.booqin.hibernate.entity.book.ShippingLabel;
import fr.uge.booqin.hibernate.entity.user.Address;
import fr.uge.booqin.hibernate.entity.user.Authority;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.service.book.ShippingLabelService;
import fr.uge.booqin.utils.MockUserUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class ShippingLabelControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ShippingLabelService shippingLabelService;

    @Test
    void testGetShippingLabel_AuthenticatedUser() throws Exception {
        long loanId = 1L;
        var lender = MockUserUtils.withUsername("Sami");
        var borrower = MockUserUtils.withUsername("Lionel");
        var addess1 = new Address(3, "Rue Gustave Eiffel", 75018, "Paris", Address.Country.FRANCE);
        var addess2 = new Address(3, "Rue Jules Ferry", 75018, "Paris", Address.Country.FRANCE);
        lender.setAddress(addess1);
        borrower.setAddress(addess2);
        ShippingLabel shippingLabel = new ShippingLabel(lender, borrower);
        User fakeUser = new User();
        fakeUser.setUsername("Yannn");
        fakeUser.setPassword("azerty");
        fakeUser.setAuthority(new Authority(Authority.AuthorityLevel.USER));
        when(shippingLabelService.getShippingLabel(loanId)).thenReturn(shippingLabel);

        mockMvc.perform(get("/shipping-label/{id}", loanId)
                        .with(user(fakeUser)))
                .andExpect(status().isOk())
                .andExpect(view().name("user/shipping-label-details"))
                .andExpect(model().attribute("lender", lender))
                .andExpect(model().attribute("borrower", borrower));
    }

    @Test
    void testGetShippingLabel_UnauthenticatedUser() throws Exception {
        long loanId = 1L;

        mockMvc.perform(get("/shipping-label/{id}", loanId))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }
}