package fr.uge.booqin.controller.user;

import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.model.book.BorrowingRequestsDetailsDTO;
import fr.uge.booqin.model.book.BorrowingsDetailsDTO;
import fr.uge.booqin.service.book.ShippingLabelService;
import fr.uge.booqin.service.collection.CollectionService;
import fr.uge.booqin.service.follow.UserFollowService;
import fr.uge.booqin.service.user.UserService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.time.LocalDateTime;

/// <summary>
/// The `UserController` class is a Spring MVC controller responsible for handling specific to user requests.
/// </summary>
@AllArgsConstructor
@Controller
public class UserController {
    private final UserService userService;
    private final CollectionService collectionService;
    private final UserFollowService userFollowService;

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
            var userProfile = userService.findByUsername(user.getUsername()).orElseThrow(() -> new UsernameNotFoundException("username not found"));
            model.addAttribute("user", userProfile);

            return "user/profile";
        }
        return "redirect:/login";
    }

    @PostMapping("/update-profile")
    public String updateUserProfile(@AuthenticationPrincipal User currentUser,
                                    @ModelAttribute("user") User updatedUser, BindingResult bindingResult,
    @PostMapping("/profile/update")

    public String updateUserProfile(@AuthenticationPrincipal User currentUser,
                                    @ModelAttribute("user") User updatedUser, BindingResult bindingResult,
                                    Model model) {
        if (currentUser == null) {
            return "redirect:/login";
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("user", updatedUser);
            return "user/register"; // Reviens sur le formulaire avec les erreurs affichées
        }

        currentUser.setUsername(updatedUser.getUsername());
        currentUser.setFirstname(updatedUser.getFirstname());
        currentUser.setLastname(updatedUser.getLastname());
        currentUser.setEmail(updatedUser.getEmail());

        if (updatedUser.getPassword() != null && !updatedUser.getPassword().isEmpty()) {
            currentUser.setPassword(userService.encodePassword(updatedUser.getPassword()));
        }

        if (updatedUser.getAddress() != null) {
            if (currentUser.getAddress() == null) {
                currentUser.setAddress(updatedUser.getAddress());
            } else {
                currentUser.getAddress().setStreetNumber(updatedUser.getAddress().getStreetNumber());
                currentUser.getAddress().setStreetName(updatedUser.getAddress().getStreetName());
                currentUser.getAddress().setZipCode(updatedUser.getAddress().getZipCode());
                currentUser.getAddress().setCity(updatedUser.getAddress().getCity());
                currentUser.getAddress().setCountry(updatedUser.getAddress().getCountry());
            }
        }

        userService.save(currentUser);

        return "redirect:/profile"; // Redirige vers la page profil après update
    }


    @GetMapping("/update-profile")
    public String updateUserForm(@AuthenticationPrincipal User user, Model model) {
        System.out.println("Page de modification du profil affichée !");
        if (user == null) {
            return "redirect:/login";
        }
        model.addAttribute("user", user);
        return "user/register"; // On réutilise register.html
    }

        userService.save(currentUser);

        return "redirect:/profile"; // Redirige vers la page profil après update
    }


    @GetMapping("/update-profile")
    public String updateUserForm(@AuthenticationPrincipal User user, Model model) {
        System.out.println("Page de modification du profil affichée !");
        if (user == null) {
            return "redirect:/login";
        }
        model.addAttribute("user", user);
        return "user/register"; // On réutilise register.html
    }




    /// Retrieves a user by its identifier and puts its details into a model.
    ///
    /// @param id The identifier of the book to be retrieved.
    /// @param model The model containing the attributes for the view.
    /// @return The view `users/user-details` filled with book information.
    /// @throws ResponseStatusException if the book doesn't exist.
    @GetMapping("/users/{id}")
    public String getUser(@PathVariable long id, Model model,Principal principal) {

        var optUser = userService.findById(id);
        if (optUser.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "user.get.notFound");
        }
        var user = optUser.orElseThrow();
        var collections = collectionService.findAllByUserUsername(user.getUsername());

        if (principal == null) {
            model.addAttribute("followText", "S'abonner");
            model.addAttribute("collections",collections);
            model.addAttribute("user", user);
            return "user/user-details";
        }

        User loggedInUser = userService.findByUsername(principal.getName()).orElseThrow(() -> new RuntimeException("User not found"));
        boolean isFollowing = userFollowService.isFollowing(loggedInUser, user);

        String followText = isFollowing ? "Se désabonner" : "S'abonner";
        followText = loggedInUser.getUsername().equals(user.getUsername()) ? "No Button" : followText;
        model.addAttribute("followText", followText);
        model.addAttribute("collections",collections);
        model.addAttribute("user", user);
        return "user/user-details";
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

    /// <summary>
    /// Displays the borrowing details page for the authenticated user.
    /// </summary>
    /// <returns>
    /// - The view "user/borrowing-details" if the user is authenticated.
    /// - A redirect to the login page if the user is not authenticated.
    /// </returns>
    @GetMapping("/borrowings/{id}")
    public String getBorrowing(@AuthenticationPrincipal User user, @PathVariable Long id, Model model) {
        if (user == null) {
            return "redirect:/login";
        }
        var borrowing = userService.getUserBorrowing(id);
        model.addAttribute("borrowing", borrowing);
        model.addAttribute("finished", borrowing.getEndDate().isBefore(LocalDateTime.now()));
        return "user/borrowing-details";
    }
}
