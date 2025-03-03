package fr.uge.booqin.controller.user;

import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.model.book.BorrowingRequestsDetailsDTO;
import fr.uge.booqin.model.book.BorrowingsDetailsDTO;
import fr.uge.booqin.security.JwtService;
import fr.uge.booqin.service.user.UserService;
import fr.uge.booqin.service.user.UserValidationService;
import lombok.AllArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

/// <summary>
/// The `UserController` class is a Spring MVC controller responsible for handling specific to user requests.
/// </summary>
@AllArgsConstructor
@Controller
public class UserController {
    private final UserService userService;
    private final UserValidationService userValidationService;
    private final JwtService jwtService;


    /// <summary>
    /// Displays the user profile page for the authenticated user.
    /// </summary>
    /// <returns>
    /// - The view "user/profile" if the user is authenticated.
    /// - A redirect to the login page if the user is not authenticated.
    /// </returns>
    @GetMapping("/profile")
    public String getUserDetails(@AuthenticationPrincipal User user, Model model) {
        if (user != null) {
            model.addAttribute("user", user);
            return "user/profile";
        }
        return "redirect:/login";
    }

    /// <summary>
    /// Displays the borrowing requests page for the authenticated user.
    /// </summary>
    /// <returns>
    /// - The view "user/borrowing-requests" if the user is authenticated.
    /// - A redirect to the login page if the user is not authenticated.
    /// </returns>
    @GetMapping("/borrowing-requests")
    public String getBorrowingRequests(@AuthenticationPrincipal User user, Model model) {
        if (user == null) {
            return "redirect:/login";
        }
        var borrowingRequests = userService.getBorrowingRequests(user.getUsername()).stream().map(BorrowingRequestsDetailsDTO::from).toList();
        model.addAttribute("borrowingRequests", borrowingRequests);
        return "user/borrowing-requests";
    }

    /// <summary>
    /// Displays the borrowings page for the authenticated user.
    /// </summary>
    /// <returns>
    /// - The view "user/borrowings" if the user is authenticated.
    /// - A redirect to the login page if the user is not authenticated.
    /// </returns>
    @GetMapping("/borrowings")
    public String getBorrowings(@AuthenticationPrincipal User user, Model model) {
        if (user == null) {
            return "redirect:/login";
        }
        var borrowingRequests = userService.getBorrowings(user.getUsername()).stream().map(BorrowingsDetailsDTO::from).toList();
        model.addAttribute("borrowings", borrowingRequests);
        return "user/borrowings";
    }
}
