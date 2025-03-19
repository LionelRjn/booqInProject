package fr.uge.booqin.controller.home;

import fr.uge.booqin.model.search.LazyBase64BookDTO;
import fr.uge.booqin.model.search.Search;
import fr.uge.booqin.service.book.AuthorService;
import fr.uge.booqin.service.book.BookService;
import fr.uge.booqin.service.collection.CollectionService;
import fr.uge.booqin.service.user.UserService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.List;

/// <summary>
/// The `HomeController` class is a Spring MVC controller responsible for handling requests
/// related to the home page and search functionality of the application.
/// It interacts with services for books, collections, and users to fetch and display data.
/// </summary>
@Controller
@AllArgsConstructor
public class HomeController {

    private final UserService userService;
    private final BookService bookService;
    private final CollectionService collectionService;
    private final AuthorService authorService;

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
    public String searchBarResult(@Valid @ModelAttribute("search") Search search, BindingResult result, Model model) {
        if (result.hasErrors()) {
            return "home";
        }
        var booksSearchResult = bookService.search(search).stream().map(LazyBase64BookDTO::new).toList();
        var collectionsSearchResult = collectionService.search(search);
        var userSearchResult = userService.search(search);
        model.addAttribute("books", booksSearchResult);
        model.addAttribute("collections", collectionsSearchResult);
        model.addAttribute("users", userSearchResult);
        return "home";
    }
}
