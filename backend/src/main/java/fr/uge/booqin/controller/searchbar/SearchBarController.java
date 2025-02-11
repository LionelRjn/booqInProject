package fr.uge.booqin.controller.searchbar;

import fr.uge.booqin.model.searchbar.Search;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class SearchBarController {

    @GetMapping("/searchbar")
    public String searchBar(@ModelAttribute("search") Search search, Model model) {
        System.out.println("ENTREEEEE");
        return "searchbar/searchbar";
    }

    @PostMapping("/searchbar-result")
    public String searchBarResult(@ModelAttribute("search") Search search, BindingResult result, Model model) {
        if (result.hasErrors()) {
            return "searchbar/searchbar";
        }
        model.addAttribute("search", search);
        return "searchbar/searchbar-result";
    }
}
