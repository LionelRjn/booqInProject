package fr.uge.booqin.controller.cart;

import fr.uge.booqin.model.collection.SmartCollectionCriteria;
import fr.uge.booqin.service.cart.CartService;
import fr.uge.booqin.service.user.EmptySearchException;
import fr.uge.booqin.service.user.UserService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;


@AllArgsConstructor
@Controller
public class CartController {

    private final CartService cartService;

    @GetMapping("/cart/add-to-cart/{id}")
    public String addToCart(Model model, @PathVariable("id") Long id, Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }
        cartService.addBookToUserCart(principal.getName(), id);
        return "redirect:/books/" + id;
    }

    @GetMapping("/cart/remove/{id}")
    public String removeFromCart(Model model, @PathVariable("id") Long id, Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }
        cartService.removeBookFromUserCart(principal.getName(), id);
        return "redirect:/cart";
    }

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
