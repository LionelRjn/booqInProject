package fr.uge.booqin.controller.book;

import fr.uge.booqin.service.book.BookService;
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
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.Objects;
import java.util.Set;

@Controller
public class RegisterBookController {
    private static final BookInfos EMPTY_BOOK_INFOS = new BookInfos("", "", "", null, null, null, null, null, Set.of());
    private static final BookCriteria EMPTY_CRITERIA = new BookCriteria("", "", "", "", 10);
    private static final int IMAGE_WIDTH = 310;
    private static final int IMAGE_HEIGHT = 500;

    private final BookService bookService;

    public RegisterBookController(BookService bookService) {
        this.bookService = Objects.requireNonNull(bookService);
    }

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

    private static byte[] resizeImage(byte[] originalImageData) throws IOException {
        var bais = new ByteArrayInputStream(originalImageData);
        var originalImage = ImageIO.read(bais);

        var scaledImage = originalImage.getScaledInstance(IMAGE_WIDTH, IMAGE_HEIGHT, Image.SCALE_SMOOTH);
        var resizedImage = new BufferedImage(IMAGE_WIDTH, IMAGE_HEIGHT, BufferedImage.TYPE_INT_RGB);

        var g2d = resizedImage.createGraphics();
        g2d.drawImage(scaledImage, 0, 0, IMAGE_WIDTH, IMAGE_HEIGHT, null);
        g2d.dispose();

        var baos = new ByteArrayOutputStream();
        ImageIO.write(resizedImage, "jpg", baos);
        return baos.toByteArray();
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
            return resizeImage(file.getBytes());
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
        var similarBook = bookService.findByInfos(bookInfos);
        if (similarBook.isPresent()) {
            model.addAttribute("similarBook", similarBook.orElseThrow());
            return "book/register-book-form";
        }
        if (cover != null) {
            bookInfos = new BookInfos(bookInfos, cover);
        }
        var persistedBook = bookService.registerBook(bookInfos);
        return "redirect:/books/" + persistedBook.getId();
    }
}
