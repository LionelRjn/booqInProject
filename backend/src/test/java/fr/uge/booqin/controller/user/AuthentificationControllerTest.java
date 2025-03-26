package fr.uge.booqin.controller.user;

import fr.uge.booqin.hibernate.entity.user.Authority;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.security.JwtService;
import fr.uge.booqin.service.user.UserService;
import fr.uge.booqin.service.user.UserValidationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthentificationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private UserValidationService userValidationService;

    @MockitoBean
    private JwtService jwtService;

    private User user;

    @BeforeEach
    void setup() {
        user = new User();
        user.setUsername("Sami");
        user.setPassword("azertyu");
        user.setEmail("Sami@gmail.com");
        user.setActive(true);
    }

    @Test
    void shouldReturnLoginPageWhenNotAuthenticated() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("user/login"));
    }

    @Test
    void shouldRedirectToAlreadyLoggedWhenAuthenticated() throws Exception {


        User fakeUser = new User();
        fakeUser.setUsername("Yannn");
        fakeUser.setPassword("azerty");
        fakeUser.setActive(true);
        fakeUser.setAuthority(new Authority(Authority.AuthorityLevel.USER));
        mockMvc.perform(get("/login").with(user(fakeUser)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/already-logged"));
    }

    @Test
    void shouldLoginUserSuccessfully() throws Exception {
        Mockito.when(userService.authenticate("Lionel", "azert")).thenReturn(true);
        Mockito.when(jwtService.generateJwt("Lionel")).thenReturn("mocked-jwt-token");

        mockMvc.perform(post("/login")
                        .param("username", "Lionel")
                        .param("password", "azert"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/home"));
    }

    @Test
    void shouldFailLoginWithIncorrectCredentials() throws Exception {
        Mockito.when(userService.authenticate("Sylv", "ffnnfzeifn")).thenReturn(false);

        mockMvc.perform(post("/login")
                        .param("username", "Sylv")
                        .param("password", "ffnnfzeifn"))
                .andExpect(status().isOk())
                .andExpect(view().name("user/login"))
                .andExpect(model().attributeExists("error"));
    }

    @Test
    void shouldReturnRegisterPage() throws Exception {
        mockMvc.perform(get("/register"))
                .andExpect(status().isOk())
                .andExpect(view().name("user/register"))
                .andExpect(model().attributeExists("user"));
    }

    @Test
    void shouldRegisterUserSuccessfully() throws Exception {
        Mockito.when(userService.findByUsername("Yann")).thenReturn(Optional.empty());
        Mockito.when(userService.findByMail("Yann@gmail.com")).thenReturn(Optional.empty());

        mockMvc.perform(post("/register")
                        .param("username", "Yann")
                        .param("password", "azerty")
                        .param("firstname", "Yann")
                        .param("lastname", "Daugr")
                        .param("email", "Yann@gmail.com"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/validation"));
    }

    @Test
    void shouldFailRegisterWhenUsernameAlreadyUsed() throws Exception {
        Mockito.when(userService.findByUsername("Sami")).thenReturn(Optional.of(user));
        mockMvc.perform(post("/register")
                        .param("username", "Sami")
                        .param("password", "otherPassword")
                        .param("firstname", "Sami")
                        .param("lastname", "mok")
                        .param("email", "goodMail@gmail.com"))
                .andExpect(status().isOk())
                .andExpect(view().name("user/register"))
                .andExpect(model().attribute("error", "This username is already taken."));
    }

    @Test
    void shouldFailRegisterWhenGmailAlreadyUsed() throws Exception {
        Mockito.when(userService.findByMail("Sami@gmail.com")).thenReturn(Optional.of(user));
        mockMvc.perform(post("/register")
                        .param("username", "Sami")
                        .param("password", "otherPassword")
                        .param("firstname", "Sami")
                        .param("lastname", "mok")
                        .param("email", "Sami@gmail.com"))
                .andExpect(status().isOk())
                .andExpect(view().name("user/register"))
                .andExpect(model().attribute("error", "This email is already in use."));
    }

    @Test
    void shouldFailRegisterWhenEmailAlreadyUsed() throws Exception {
        Mockito.when(userService.findByMail("Sami@gmail.com")).thenReturn(Optional.of(user));

        mockMvc.perform(post("/register")
                        .param("username", "Sami")
                        .param("password", "azerty")
                        .param("firstname", "Sami")
                        .param("lastname", "mok")
                        .param("email", "Sami@gmail.com"))

                .andExpect(status().isOk())
                .andExpect(view().name("user/register"))
                .andExpect(model().attributeExists("error"));
    }

    @Test
    void shouldRedirectToLoginOnLogout() throws Exception {
        mockMvc.perform(get("/logout"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?logout"));
    }

    @Test
    void shouldValidateUserSuccessfully() throws Exception {
        Mockito.when(userService.userValidations("123456")).thenReturn(true);

        mockMvc.perform(post("/validation")
                        .param("code", "123456"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void shouldFailValidationWithInvalidCode() throws Exception {
        Mockito.when(userService.userValidations("000000")).thenReturn(false);

        mockMvc.perform(post("/validation")
                        .param("code", "000000"))
                .andExpect(status().isOk())
                .andExpect(view().name("user/validation"))
                .andExpect(model().attributeExists("error"));
    }

    @Test
    void shouldReturnValidationPage() throws Exception {
        mockMvc.perform(get("/validation"))
                .andExpect(status().isOk())
                .andExpect(view().name("user/validation"))
                .andExpect(model().attributeExists("userValidation"));
    }
}
