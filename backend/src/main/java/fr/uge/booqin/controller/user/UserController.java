package fr.uge.booqin.controller.user;

import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.security.JwtService;
import fr.uge.booqin.service.book.BookService;
import fr.uge.booqin.service.user.UserService;
import fr.uge.booqin.service.user.UserValidationService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Base64;
import java.util.Objects;

@AllArgsConstructor
@Controller
public class UserController {
    private final UserService userService;
    private final UserValidationService userValidationService;
    private final JwtService jwtService;


    /**
     * Displays the user validation page.
     *
     * @param model The model for the view.
     * @return The user validation view.
     */
    @GetMapping("/profile")
    public String getUserDetails(@AuthenticationPrincipal User user, Model model) {
        if (user != null) {
            model.addAttribute("user", user);
            return "user/profile";
        }
        return "redirect:/login";
    }



    /// Retrieves a user by its identifier and puts its details into a model.
    ///
    /// @param id The identifier of the book to be retrieved.
    /// @param model The model containing the attributes for the view.
    /// @return The view `users/user-details` filled with book information.
    /// @throws ResponseStatusException if the book doesn't exist.
    @GetMapping("/users/{id}")
    public String getUser(@PathVariable long id, Model model) {
        var optUser = userService.findById(id);
        if (optUser.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "user.get.notFound");
        }
        var user = optUser.orElseThrow();

        model.addAttribute("user", user);
        return "user/user-details";
    }


}
