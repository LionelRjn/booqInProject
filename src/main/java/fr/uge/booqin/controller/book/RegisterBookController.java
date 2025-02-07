package fr.uge.booqin.controller.book;

import fr.uge.booqin.hibernate.entity.book.Book;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Set;

@Controller
public class RegisterBookController {
    private static final BookInfos EMPTY_BOOK_INFOS = new BookInfos();

    public record BookCriteria(
            String name,
            String author,
            String publisher,
            @Positive(message = "{publishedYear.positive}") Integer publishedYear,
            @Pattern(regexp = "\\d{10}|\\d{13}|^$", message = "{isbn.pattern}") String isbn) {

    }

    @GetMapping("/register-book-search")
    public String searchForm(Model model) {
        model.addAttribute("criteria", new BookCriteria("", "", "", null, ""));
        return "book/register-book-search";
    }

    @PostMapping("/register-book-search")
    public String processSearchForm(@Valid @ModelAttribute("criteria") BookCriteria criteria, BindingResult result, Model model) {
        if (result.hasErrors()) {
            return "book/register-book-search";
        }
        model.addAttribute("searchedBook", criteria);
        return "book/register-book-search";
    }

    @GetMapping("/register-book-form")
    public String userForm(Model model) {
        model.addAttribute("bookInfos", EMPTY_BOOK_INFOS);
        return "book/register-book-form";
    }

    @PostMapping("/register-book-form")
    public String processRegisterForm(@Valid BookInfos bookInfos, BindingResult result, Model model) {
        if (result.hasErrors()) {
            return "book/register-book-form";
        }
        model.addAttribute("bookInfos", EMPTY_BOOK_INFOS);
        model.addAttribute("addedBook", bookInfos);
        return "book/register-book-form";
    }
}
