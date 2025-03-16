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
/// The `UserController` class is a Spring MVC controller responsible for handling specific to user requests.
/// </summary>
@AllArgsConstructor
@Controller
public class ShippingLabelController {
    private final ShippingLabelService shippingLabelService;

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
