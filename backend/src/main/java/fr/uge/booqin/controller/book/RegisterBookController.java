package fr.uge.booqin.controller.book;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.util.Base64;
import java.util.Set;

@Controller
public class RegisterBookController {
    private static final BookInfos EMPTY_BOOK_INFOS = new BookInfos("", null, "", null, null, "", "", null, Set.of());
    private static final BookCriteria EMPTY_CRITERIA = new BookCriteria("", "", "", null, 10);

    public record BookCriteria(
            @Size(max = 100, message = "{bookInfos.name.length}")
            String title,
            @Size(max = 100, message = "{bookInfos.author.length}")
            String author,
            @Size(max = 100, message = "{bookInfos.publisher.length}")
            String publisher,
            @Pattern(regexp = "\\d{10}|\\d{13}|^$", message = "{isbn.pattern}")
            String isbn,
            @Positive
            int pageNumber) {

    }

    @GetMapping("/register-book-search")
    public String searchForm(Model model) {
        model.addAttribute("criteria", EMPTY_CRITERIA);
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

    private static boolean isImage(MultipartFile file) {
        try {
            return ImageIO.read(file.getInputStream()) != null;
        } catch (IOException e) {
            return false;
        }
    }

    private byte[] validateAndExtractImage(MultipartFile file, BindingResult result) {
        if (file.isEmpty()) {
            return null;
        }
        if (!isImage(file)) {
            result.rejectValue("cover", "book.form.register.cover.error.format");
            return null;
        }
        try {
            return file.getBytes();
        } catch (IOException e) {
            result.rejectValue("cover", "book.form.register.cover.error.open");
            return null;
        }
    }

    @PostMapping("/register-book-form")
    public String processRegisterForm(@Valid BookInfos bookInfos,
                                      BindingResult result,
                                      @RequestParam("file") MultipartFile file,
                                      Model model) {
        var cover = validateAndExtractImage(file, result);
        if (result.hasErrors()) {
            model.addAttribute("bookInfos", bookInfos);
            return "book/register-book-form";
        }
        model.addAttribute("bookInfos", EMPTY_BOOK_INFOS);
        model.addAttribute("addedBook", bookInfos);
        if (cover != null) model.addAttribute("image", "data:image/png;base64," + Base64.getEncoder().encodeToString(cover));
        return "book/register-book-form";
    }
}
