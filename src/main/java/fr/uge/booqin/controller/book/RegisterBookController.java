package fr.uge.booqin.controller.book;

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
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Base64;
import java.util.Set;

@Controller
public class RegisterBookController {
    private static final BookInfos EMPTY_BOOK_INFOS = new BookInfos("", "", "", null, "", "", null, Set.of());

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
    public String processRegisterForm(@Valid @ModelAttribute BookInfos bookInfos,
                                      BindingResult result,
                                      @RequestParam("file") MultipartFile file,
                                      Model model) {
        if (result.hasErrors()) {
            return "book/register-book-form";
        }
        byte[] cover = null;
        if (!file.isEmpty()) {
            try {
                cover = file.getBytes();
            } catch (IOException e) {
                throw new AssertionError(e);
            }
        }
        model.addAttribute("bookInfos", EMPTY_BOOK_INFOS);
        model.addAttribute("addedBook", bookInfos);
        if (cover != null) model.addAttribute("image", "data:image/png;base64," + Base64.getEncoder().encodeToString(cover));
        return "book/register-book-form";
    }
}
