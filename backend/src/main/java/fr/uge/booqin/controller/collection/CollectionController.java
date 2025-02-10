package fr.uge.booqin.controller.collection;

import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class CollectionController {

    @GetMapping("/create-empty-collection")
    public String createEmptyCollection(Model model) {
        model.addAttribute("collection", new BookCollection());
        return "collection/create-empty-collection";
    }

    @PostMapping("/create-empty-collection")
    public String createEmptyCollectionProcess(@Valid @ModelAttribute("collection") BookCollection collection, BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            return "collection/create-empty-collection";
        }
        return "collection/create-empty-collection";
    }
}
