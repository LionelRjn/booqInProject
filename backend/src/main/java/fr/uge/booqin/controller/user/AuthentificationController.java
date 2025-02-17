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


    @GetMapping("/login")
    public String login(Model model) {
        return "login";
    }

    @PostMapping("/login")
    public String loginUser(@RequestParam String username, @RequestParam String password, Model model, HttpServletResponse response) {
        if (userService.authenticate(username, password)) {
            var jwt = jwtService.generateJwt(username);
            Cookie cookie = new Cookie("JWT", jwt);
            cookie.setHttpOnly(true);  // Empêche l'accès au cookie via JavaScript
            cookie.setSecure(true);    // Assure que le cookie est envoyé uniquement sur HTTPS
            cookie.setPath("/");       // Le cookie est disponible pour tout le site
            response.addCookie(cookie);
            return "redirect:/home";
        }
        model.addAttribute("error", "Nom d'utilisateur ou mot de passe incorrect.");
        return "login";
    }

    @GetMapping("/register")
    public String register(Model model) {
        model.addAttribute("user", new User());
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute("user") User user, BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            return "register";
        }


        if (userService.findByUsername(user.getUsername()).isPresent()) {
            model.addAttribute("error", "Ce nom d'utilisateur est déjà pris.");
            return "register";
        }

        if (userService.findByMail(user.getEmail()).isPresent()) {
            model.addAttribute("error", "Ce mail est déja utilisé");
            return "register";
        }

        userService.registerUser(user);
        return "redirect:/validation";
    }

    @GetMapping("/home")
    public String home(@ModelAttribute("search") Search search, Model model) {
        return "home";
    }

    @GetMapping("/logout")
    public String logout() {
        return "redirect:/login";
    }

    @PostMapping("/validation")
    public String validationUser(@Valid @ModelAttribute("userValidation") UserValidation userValidation,BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            return "validation";
        }
        if (!userService.userValidations(userValidation.getCode())) {
            model.addAttribute("error", "Code invalid ou expiré");
            return "validation";
        }
        return "redirect:/login";
    }




    @GetMapping("/validation")
    public String validation(Model model) {
        model.addAttribute("userValidation", new UserValidation());
        return "validation";
    }
}
