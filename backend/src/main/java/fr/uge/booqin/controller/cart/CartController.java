package fr.uge.booqin.controller.cart;

import fr.uge.booqin.service.cart.CartService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

/// <summary>
/// The `CartController` class is a Spring MVC controller responsible for handling
/// requests related to user shopping carts.
/// </summary>
@AllArgsConstructor
@Controller
public class CartController {

    private final CartService cartService;

    /// <summary>
    /// Handles GET requests to the `/cart/add-to-cart/{id}` endpoint.
    /// This method adds a book to the authenticated user's cart.
    /// </summary>
    /// <param name="id">The ID of the book to add to the cart.</param>
    /// <returns>
    /// - A redirect to the book details page if the book is successfully added.
    /// - A redirect to the login page if the user is not authenticated.
    /// </returns>
    @GetMapping("/cart/add-to-cart/{id}")
    public String addToCart(Model model, @PathVariable("id") Long id, Principal principal, RedirectAttributes redirectAttributes) {
        if (principal == null) {
            return "redirect:/login";
        }
        cartService.addBookToUserCart(principal.getName(), id);
        redirectAttributes.addFlashAttribute("successMessage", "Successfully added to your cart.");

        return "redirect:/books/" + id;
    }

    /// <summary>
    /// Handles GET requests to the `/cart/remove/{id}` endpoint.
    /// This method removes a book from the authenticated user's cart.
    /// </summary>
    /// <param name="id">The ID of the book to remove from the cart.</param>
    /// <returns>
    /// - A redirect to the cart page if the book is successfully removed.
    /// - A redirect to the login page if the user is not authenticated.
    /// </returns>
    @GetMapping("/cart/remove/{id}")
    public String removeFromCart(Model model, @PathVariable("id") Long id, Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }
        cartService.removeBookFromUserCart(principal.getName(), id);
        return "redirect:/cart";
    }

    /// <summary>
    /// Handles GET requests to the `/cart` endpoint.
    /// This method displays the authenticated user's cart.
    /// </summary>
    /// <returns>
    /// - The view "cart/cart" if the user is authenticated.
    /// - A redirect to the login page if the user is not authenticated.
    /// </returns>
    @GetMapping("/cart")
    public String getUserCart(Model model, Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }
        var cart = cartService.getUserCart(principal.getName());
        model.addAttribute("cart", cart);
        return "cart/cart";
    }
}