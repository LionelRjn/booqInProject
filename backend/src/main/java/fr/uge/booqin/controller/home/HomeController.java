package fr.uge.booqin.controller.home;

import fr.uge.booqin.model.search.LazyBase64BookDTO;
import fr.uge.booqin.model.search.Search;
import fr.uge.booqin.service.book.AuthorService;
import fr.uge.booqin.service.book.BookService;
import fr.uge.booqin.service.collection.CollectionService;
import fr.uge.booqin.service.search.SearchFactory;
import fr.uge.booqin.service.user.UserService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.security.Principal;
import java.util.List;

/// <summary>
/// The `HomeController` class is a Spring MVC controller responsible for handling requests
/// related to the home page and search functionality of the application.
/// It interacts with services for books, collections, and users to fetch and display data.
/// </summary>
@Controller
@AllArgsConstructor
public class HomeController {

    private final SearchFactory searchFactory;

    @ModelAttribute("items") // Permet de rendre cette liste dispo sur toutes les pages
    public List<String> populateItems() {
        return List.of("Livre 1", "Livre 2", "Livre 3", "Livre 4");
    }

    /// <summary>
    /// This method initializes the home page and adds a `Search` object to the model.
    /// </summary>
    @GetMapping("/home")
    public String home(@ModelAttribute("search") Search search) {
        return "home";
    }

    /// <summary>
    /// This method processes the search query, validates the input, and retrieves results
    /// for books, collections, and users based on the search criteria.
    /// </summary>
    @PostMapping("/search-result")
    public String searchBarResult(@Valid @ModelAttribute("search") Search search, BindingResult result, Model model, Principal principal) {
        if (result.hasErrors()) {
            return "home";
        }
        var res =  searchFactory.getStrategy(principal).search(search);
        model.addAttribute("books", res.books());
        model.addAttribute("collections", res.collections());
        model.addAttribute("users", res.users());
        return "home";
    }
}
