package fr.uge.booqin.controller.user;

import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.hibernate.entity.user.UserValidation;
import fr.uge.booqin.model.searchbar.Search;
import fr.uge.booqin.security.JwtService;
import fr.uge.booqin.service.user.UserService;
import fr.uge.booqin.service.user.UserValidationService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;

import java.security.Principal;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@AllArgsConstructor
@Controller
public class AuthentificationController {
    private final UserService userService;
    private final UserValidationService userValidationService;
    private final JwtService jwtService;

    /**
     * Displays the login page.
     *
     * @param principal The connected user (if any).
     * @param model     The model for the view.
     * @return The login view or a redirection if the user is already logged in.
     */
    @GetMapping("/login")
    public String login(Principal principal, Model model) {
        if (principal != null) {
            System.out.println(principal.getName());
            return "redirect:/already-logged";
        }
        System.out.println(principal);
        return "user/login";
    }

    /**
     * Authenticates a user.
     *
     * @param username The username.
     * @param password The password.
     * @param model    The model for the view.
     * @param response The HTTP response to add a JWT cookie.
     * @return Redirects to the home page on success, otherwise returns the login page with an error message.
     */
    @PostMapping("/login")
    public String loginUser(@RequestParam String username, @RequestParam String password, Model model, HttpServletResponse response) {
        if (userService.authenticate(username, password)) {
            var jwt = jwtService.generateJwt(username);
            Cookie cookie = new Cookie("JWT", jwt);
            cookie.setHttpOnly(true);  // Prevents access to the cookie via JavaScript
            cookie.setSecure(true);    // Ensures the cookie is sent only over HTTPS
            cookie.setPath("/");       // The cookie is available throughout the site
            response.addCookie(cookie);
            return "redirect:/home";
        }
        model.addAttribute("error", "Incorrect username or password.");
        return "user/login";
    }

    /**
     * Displays the registration page.
     *
     * @param model The model for the view.
     * @return The registration view.
     */
    @GetMapping("/register")
    public String register(Model model) {
        model.addAttribute("user", new User());
        return "user/register";
    }

    /**
     * Registers a new user.
     *
     * @param user          The user to register.
     * @param bindingResult The result of the form validation.
     * @param model         The model for the view.
     * @return Redirects to the validation page on success, otherwise returns the registration page with an error message.
     */
    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute("user") User user, BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            return "user/register";
        }

        if (userService.findByUsername(user.getUsername()).isPresent()) {
            model.addAttribute("error", "This username is already taken.");
            return "user/register";
        }

        if (userService.findByMail(user.getEmail()).isPresent()) {
            model.addAttribute("error", "This email is already in use.");
            return "user/register";
        }

        userService.registerUser(user);
        return "redirect:/validation";
    }

    /**
     * Displays the page informing the user that they are already logged in.
     *
     * @param model The model for the view.
     * @return The view indicating that the user is already logged in.
     */
    @GetMapping("/already-logged")
    public String alreadyLogged(Model model) {
        model.addAttribute("message", "You are already logged in!");
        return "user/alreadyLogged";
    }

    /**
     * Displays the home page.
     *
     * @param search The search object for the search bar.
     * @param model  The model for the view.
     * @return The home page view.
     */
    @GetMapping("/home")
    public String home(@ModelAttribute("search") Search search, Model model) {
        return "home";
    }

    /**
     * Logs out the user.
     *
     * @return Redirects to the login page.
     */
    @GetMapping("/logout")
    public String logout() {
        return "redirect:/login";
    }

    /**
     * Validates the user using a validation code.
     *
     * @param userValidation The object containing the validation code.
     * @param bindingResult  The result of the form validation.
     * @param model          The model for the view.
     * @return Redirects to the login page on success, otherwise returns the validation page with an error message.
     */
    @PostMapping("/validation")
    public String validationUser(@Valid @ModelAttribute("userValidation") UserValidation userValidation, BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            return "user/validation";
        }
        if (!userService.userValidations(userValidation.getCode())) {
            model.addAttribute("error", "Invalid or expired code.");
            return "user/validation";
        }
        userValidationService.registerValidationTime(userValidation.getCode());
        return "redirect:/login";
    }

    /**
     * Displays the user validation page.
     *
     * @param model The model for the view.
     * @return The user validation view.
     */
    @GetMapping("/validation")
    public String validation(Model model) {
        model.addAttribute("userValidation", new UserValidation());
        return "user/validation";
    }

}
