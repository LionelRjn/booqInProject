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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;


@AllArgsConstructor
@Controller
public class CartController {

    private final CartService cartService;

    @GetMapping("/cart/add-to-cart/{id}")
    public String addToCart(Model model, @PathVariable("id") Long id, Principal principal) {
        cartService.addBookToUserCart(principal.getName(), id);
        return "redirect:/books/" + id;
    }
}
