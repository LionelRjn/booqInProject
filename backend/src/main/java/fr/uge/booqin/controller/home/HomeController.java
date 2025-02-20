package fr.uge.booqin.controller.home;

import fr.uge.booqin.model.search.LazyBase64BookInfos;
import fr.uge.booqin.model.search.Search;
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

@Controller
@AllArgsConstructor
public class HomeController {

    private final UserService userService;
    private final BookService bookService;
    private final CollectionService collectionService;


    @GetMapping("/home")
    public String home(@Valid @ModelAttribute("search") Search search, Model model) {
        return "home";
    }

    @PostMapping("/search-result")
    public String searchBarResult(@Valid @ModelAttribute("search") Search search, BindingResult result, Model model) {
        if (result.hasErrors()) {
            return "home";
        }
        var booksSearchResult = bookService.search(search).stream().map(LazyBase64BookInfos::new).toList();
        var collectionsSearchResult = collectionService.search(search);
        var userSearchResult = userService.search(search);
        model.addAttribute("books", booksSearchResult);
        model.addAttribute("collections", collectionsSearchResult);
        model.addAttribute("users", userSearchResult);
        return "home";
    }
}
