package fr.uge.booqin.controller.searchbar;

import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.model.searchbar.BookResultInfos;
import fr.uge.booqin.model.searchbar.Search;
import fr.uge.booqin.service.book.BookService;
import fr.uge.booqin.service.collection.CollectionService;
import fr.uge.booqin.service.user.UserService;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.Base64;

@AllArgsConstructor
@Controller
public class SearchBarController {

    private final UserService userService;
    private final BookService bookService;
    private final CollectionService collectionService;

//    @Bean
//    public CommandLineRunner init() {
//
//        return args -> {
//            userService.populateMockData();
//            bookService.populateMockData();
//            collectionService.populateMockData();
//        };
//    }


    @PostMapping("/searchbar-result")
    public String searchBarResult(@ModelAttribute("search") Search search, BindingResult result, Model model) {
        if (result.hasErrors()) {
            return "home";
        }
        var booksSearchResult = bookService.search(search).stream().map(BookResultInfos::new).toList();
        var collectionsSearchResult = collectionService.search(search);
        var userSearchResult = userService.search(search);
        model.addAttribute("books", booksSearchResult);
        model.addAttribute("collections", collectionsSearchResult);
        model.addAttribute("users", userSearchResult);
        userService.findByUsername(search.content());
        model.addAttribute("search", search);
        return "home";
    }
}
