package fr.uge.booqin.controller.user;

import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.service.user.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthentificationController {
    private final UserService userService;

    public AuthentificationController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String login(Model model) {
        return "login";
    }

    @PostMapping("/login")
    public String loginUser(@RequestParam String username, @RequestParam String password, Model model) {
        if (userService.authenticate(username, password)) {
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
        return "redirect:/login";
    }

    @GetMapping("/home")
    public String home(Model model) {
        return "home";
    }

    @GetMapping("/logout")
    public String logout() {
        return "redirect:/login";
    }
}
