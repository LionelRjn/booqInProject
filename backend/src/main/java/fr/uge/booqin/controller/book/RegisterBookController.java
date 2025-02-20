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
import java.util.Objects;
import java.util.Set;

/// A Spring controller for handling book registration.
///
/// ## Endpoints
/// - `GET /register-book-form`: Displays the book registration form.
/// - `POST /register-book-form`: Processes the book registration request.
///
/// ## Dependencies
/// - {@link BookService} : Handles book retrieval and registration.
@Controller
public class RegisterBookController {
    private static final BookInfos EMPTY_BOOK_INFOS = new BookInfos("", "", "", null, null, null, null, null, Set.of());
    private static final BookCriteria EMPTY_CRITERIA = new BookCriteria("", "", "", "");
    private static final int IMAGE_WIDTH = 310;
    private static final int IMAGE_HEIGHT = 500;

    private final BookService bookService;

    /// Initializes the controller with the book service.
    ///
    /// @param bookService The service responsible for handling book operations.
    /// @throws NullPointerException if `bookService` is null.
    public RegisterBookController(BookService bookService) {
        this.bookService = Objects.requireNonNull(bookService);
    }

    // TODO: pagination
    public record BookCriteria(
            @Size(max = 100, message = "{bookInfos.name.length}")
            String title,
            @Size(max = 100, message = "{bookInfos.author.length}")
            String author,
            @Size(max = 100, message = "{bookInfos.publisher.length}")
            String publisher,
            @Pattern(regexp = "\\d{9}[0-9X]|\\d{13}|^$", message = "{isbn.pattern}")
            String isbn) {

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

    /// Displays the book registration form.
    ///
    /// @param model The model used to store attributes for the view.
    /// @return The view `"book/register-book-form"`.
    @GetMapping("/register-book-form")
    public String userForm(Model model) {
        model.addAttribute("bookInfos", EMPTY_BOOK_INFOS);
        return "book/register-book-form";
    }

    /// Checks if the uploaded file is an image.
    ///
    /// @param file The file to check.
    /// @return `true` if the file is an image, otherwise `false`.
    private static boolean isImage(MultipartFile file) {
        try {
            return ImageIO.read(file.getInputStream()) != null;
        } catch (IOException e) {
            return false;
        }
    }

    /// Resizes the uploaded image to `IMAGE_WIDTH x IMAGE_HEIGHT` pixels.
    ///
    /// @param originalImageData The byte array of the original image.
    /// @return A resized byte array of the image.
    /// @throws IOException If an error occurs while processing the image.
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

    /// Validates and extracts the uploaded image.
    ///
    /// ## Error Handling
    /// - Rejects the image if it is empty or not in a valid format.
    /// - Rejects the image if an error occurs during processing.
    ///
    /// @param file The uploaded image file.
    /// @param result The validation result object.
    /// @return A byte array of the resized image if valid, otherwise `null`.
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

    /// Processes the book registration form submission. The user need to be authenticated to access this endpoint.
    ///
    /// ## Behavior
    /// - Validates the form data and the uploaded image.
    /// - Checks if a similar book already exists.
    /// - If validation fails, returns the form with errors.
    /// - If a similar book exists, returns the form with a suggestion.
    /// - If valid, registers the book and redirects to its detail page.
    ///
    /// @param bookInfos The book details submitted by the user.
    /// @param result The validation result.
    /// @param file The uploaded book cover image.
    /// @param model The model for storing attributes.
    /// @return The form view or a redirect to the book details page.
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
            bookInfos = bookInfos.updateCover(cover);
        }
        var persistedBook = bookService.registerBook(bookInfos);
        return "redirect:/books/" + persistedBook.getId();
    }
}
