package fr.uge.booqin.controller.book;

import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.service.book.ShippingLabelService;
import lombok.AllArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/// <summary>
/// The `ShippingLabelController` class is a Spring MVC controller responsible for handling
/// requests related to shipping labels.
/// </summary>
@AllArgsConstructor
@Controller
public class ShippingLabelController {
    private final ShippingLabelService shippingLabelService;

    /// <summary>
    /// Handles GET requests to the `/shipping-label/{id}` endpoint.
    /// This method retrieves the shipping label details for a specific loan and displays them.
    /// </summary>
    /// <param name="id">The ID of the loan for which the shipping label is requested.</param>
    /// <returns>
    /// - The view "user/shipping-label-details" if the user is authenticated.
    /// - A redirect to the login page if the user is not authenticated.
    /// </returns>
    @GetMapping("/shipping-label/{id}")
    public String getShippingLabel(@PathVariable long id, Model model, @AuthenticationPrincipal User user) {
        if (user == null) {
            return "redirect:/login";
        }
        var shippingLabel = shippingLabelService.getShippingLabel(id);
        model.addAttribute("lender", shippingLabel.getLender());
        model.addAttribute("borrower", shippingLabel.getRecipient());
        return "user/shipping-label-details";
    }
}