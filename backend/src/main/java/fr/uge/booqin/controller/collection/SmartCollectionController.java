package fr.uge.booqin.controller.collection;

import fr.uge.booqin.model.collection.SmartCollectionCriteria;
import fr.uge.booqin.service.book.BookService;
import fr.uge.booqin.service.collection.CollectionService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@AllArgsConstructor
@Controller
public class SmartCollectionController {

    private final BookService bookService;
    private final CollectionService collectionService;

    @GetMapping("/smart-collection")
    public String smartCollectionForm(@ModelAttribute("criteria") SmartCollectionCriteria criteria, Model model) {
        return "collection/smart-collection-form";
    }

    @PostMapping("/smart-collection")
    public String smartCollectionFormResult(@Valid @ModelAttribute("criteria") SmartCollectionCriteria criteria, BindingResult bindingResult, Model model) {
        criteria.validate(bindingResult);
        if (bindingResult.hasErrors()) {
            return "collection/smart-collection-form";
        }
        var booksResult = bookService.advancedSearch(criteria);
        return "collection/smart-collection-form";
    }
}
