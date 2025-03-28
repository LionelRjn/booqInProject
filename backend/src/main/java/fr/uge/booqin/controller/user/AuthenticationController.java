package fr.uge.booqin.controller.user;

import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.hibernate.entity.user.UserValidation;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;

/// Controller handling all authentication-related operations.
///
/// Manages user login, registration, validation, and logout processes.
/// Includes JWT cookie handling for authenticated sessions.
@AllArgsConstructor
@Controller
public class AuthenticationController {
    private final UserService userService;
    private final UserValidationService userValidationService;
    private final JwtService jwtService;

    /// Displays the login page or redirects if already authenticated.
    ///
    /// @param principal Currently authenticated user (nullable)
    /// @param model View model container
    /// @return String view path:
    ///         - "user/login" for unauthenticated users
    ///         - Redirect to "/already-logged" if authenticated
    @GetMapping("/login")
    public String login(Principal principal, Model model) {
        if (principal != null) {
            System.out.println(principal.getName());
            return "redirect:/already-logged";
        }
        System.out.println(principal);
        return "user/login";
    }

    /// Processes user login credentials.
    ///
    /// On successful authentication:
    /// - Generates JWT token
    /// - Sets secure HTTP-only cookie
    /// - Redirects to home page
    ///
    /// @param username User's login identifier
    /// @param password User's secret credential
    /// @param model View model for error messages
    /// @param response HTTP response for cookie setting
    /// @return String path:
    ///         - Redirect to "/home" on success
    ///         - "user/login" with error message on failure
    @PostMapping("/login")
    public String loginUser(@RequestParam String username, @RequestParam String password, Model model, HttpServletResponse response) {
        if (userService.authenticate(username, password)) {
            var jwt = jwtService.generateJwt(username);
            Cookie cookie = new Cookie("JWT", jwt);
            cookie.setHttpOnly(true);
            cookie.setSecure(true);
            cookie.setPath("/");
            response.addCookie(cookie);
            return "redirect:/home";
        }
        model.addAttribute("error", "Incorrect username or password.");
        return "user/login";
    }

    /// Displays user registration form.
    ///
    /// @param model View model containing empty User object
    /// @return String view path "user/register"
    @GetMapping("/register")
    public String register(Model model) {
        model.addAttribute("user", new User());
        return "user/register";
    }

    /// Processes new user registration.
    ///
    /// Validates:
    /// - Form constraints
    /// - Unique username
    /// - Unique email
    ///
    /// @param user User registration data
    /// @param bindingResult Validation results
    /// @param model View model for error messages
    /// @return String path:
    ///         - Redirect to "/validation" on success
    ///         - "user/register" with errors on failure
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

    /// Displays already-logged-in notification page.
    ///
    /// @param model View model containing status message
    /// @return String view path "user/alreadyLogged"
    @GetMapping("/already-logged")
    public String alreadyLogged(Model model) {
        model.addAttribute("message", "You are already logged in!");
        return "user/alreadyLogged";
    }



    /// Handles user logout process.
    ///
    /// Note: Actual session invalidation should be handled
    /// by Spring Security configuration.
    ///
    /// @return String redirect to "/login"
    @GetMapping("/logout")
    public String logout() {
        return "redirect:/login";
    }

    /// Processes account validation code.
    ///
    /// @param userValidation Contains validation code
    /// @param bindingResult Code validation results
    /// @param model View model for error messages
    /// @return String path:
    ///         - Redirect to "/login" on success
    ///         - "user/validation" with error on failure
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

    /// Displays account validation form.
    ///
    /// @param model View model containing empty validation object
    /// @return String view path "user/validation"
    @GetMapping("/validation")
    public String validation(Model model) {
        model.addAttribute("userValidation", new UserValidation());
        return "user/validation";
    }

}
