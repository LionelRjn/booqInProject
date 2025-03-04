package fr.uge.booqin.controller.book;

import fr.uge.booqin.api.BookAPIAdapter;
import fr.uge.booqin.api.GoogleBooksAPI;
import fr.uge.booqin.api.OpenLibraryAPI;
import fr.uge.booqin.service.book.BookService;
import fr.uge.booqin.utils.ImageUtils;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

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
    private static final BookAPIAdapter.BookCriteria EMPTY_CRITERIA = new BookAPIAdapter.BookCriteria("", "", "", "", 1);

    private final BookService bookService;
    private final GoogleBooksAPI googleBooksAPI;
    private final OpenLibraryAPI openLibraryAPI;

    /// Initializes the controller with the book service.
    ///
    /// @param bookService The service responsible for handling book operations.
    /// @throws NullPointerException if `bookService` is null.
    public RegisterBookController(BookService bookService, GoogleBooksAPI googleBooksAPI, OpenLibraryAPI openLibraryAPI) {
        this.bookService = Objects.requireNonNull(bookService);
        this.googleBooksAPI = Objects.requireNonNull(googleBooksAPI);
        this.openLibraryAPI = Objects.requireNonNull(openLibraryAPI);
    }

    @GetMapping("/register-book-search")
    public String searchForm(Model model) {
        model.addAttribute("criteria", EMPTY_CRITERIA);
        return "book/register-book-search";
    }

    @PostMapping("/register-book-search")
    public String processSearchForm(@Valid @ModelAttribute("criteria") BookAPIAdapter.BookCriteria criteria, BindingResult result, Model model) {
        if (result.hasErrors()) {
            return "book/register-book-search";
        }
        model.addAttribute("searchedBook", criteria);
        //model.addAttribute("result", googleBooksAPI.searchBooks(criteria));
        //model.addAttribute("result", openLibraryAPI.searchBooks(criteria));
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
        if (!ImageUtils.isImage(file)) {
            result.rejectValue("cover", "book.form.register.cover.error.format");
            return null;
        }
        try {
            return ImageUtils.resizeImage(file.getBytes());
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
