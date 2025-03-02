package fr.uge.booqin.controller.user;

import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.model.book.BorrowingRequestDetailsDTO;
import fr.uge.booqin.security.JwtService;
import fr.uge.booqin.service.user.UserService;
import fr.uge.booqin.service.user.UserValidationService;
import lombok.AllArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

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

    @GetMapping("/borrowing-requests")
    public String getBorrowingRequests(@AuthenticationPrincipal User user, Model model) {
        if (user == null) {
            return "redirect:/login";
        }
        var borrowingRequests = userService.getBorrowingRequests(user.getUsername()).stream().map(BorrowingRequestDetailsDTO::from).toList();
        model.addAttribute("borrowingRequests", borrowingRequests);
        return "user/borrowing-requests";
    }



}
