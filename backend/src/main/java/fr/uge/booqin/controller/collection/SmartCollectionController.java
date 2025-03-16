package fr.uge.booqin.controller.collection;

import fr.uge.booqin.model.collection.SmartCollectionCriteria;
import fr.uge.booqin.model.search.LazyBase64BookDTO;
import fr.uge.booqin.service.book.BookService;
import fr.uge.booqin.service.collection.CollectionService;
import fr.uge.booqin.service.user.EmptySearchException;
import fr.uge.booqin.service.user.UserService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

/// <summary>
/// The `SmartCollectionController` class is a Spring MVC controller responsible for handling requests
/// related to the creation and management of smart collections.
/// It interacts with services for users to create smart collections based on user-defined criteria.
/// </summary>
@AllArgsConstructor
@Controller
public class SmartCollectionController {

    private final UserService userService;

    /// <summary>
    /// Handles GET requests to the `/smart-collection` endpoint.
    /// This method initializes the smart collection creation form and adds a `SmartCollectionCriteria`
    /// object to the model.
    /// </summary>
    @GetMapping("/smart-collection")
    public String smartCollectionForm(@ModelAttribute("criteria") SmartCollectionCriteria criteria, Model model) {
        return "collection/smart-collection-form";
    }

    /// <summary>
    /// Handles POST requests to the `/smart-collection` endpoint.
    /// This method processes the smart collection creation form, validates the input criteria,
    /// and creates a smart collection for the authenticated user.
    /// </summary>
    /// <returns>
    /// - Returns the form view if there are validation errors.
    /// - Redirects to the login page if the user is not authenticated.
    /// - Redirects back to the smart collection form with a success or error message after processing.
    /// </returns>
    @PostMapping("/smart-collection")
    public String smartCollectionFormResult(@Valid @ModelAttribute("criteria") SmartCollectionCriteria criteria, BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes, Principal principal) {
        criteria.validate(bindingResult);
        if (bindingResult.hasErrors()) {
            return "collection/smart-collection-form";
        }
        if (principal == null) {
            return "redirect:/login";
        }
        var username = principal.getName();
        try {
            var collection = userService.createSmartCollection(username, criteria);
            redirectAttributes.addFlashAttribute("successMessage", "/collection/" + collection.getId());
        } catch (EmptySearchException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/smart-collection";
    }
}
