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

@AllArgsConstructor
@Controller
public class SmartCollectionController {

    private final BookService bookService;
    private final CollectionService collectionService;
    private final UserService userService;

    @GetMapping("/smart-collection")
    public String smartCollectionForm(@ModelAttribute("criteria") SmartCollectionCriteria criteria, Model model) {
        return "collection/smart-collection-form";
    }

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
