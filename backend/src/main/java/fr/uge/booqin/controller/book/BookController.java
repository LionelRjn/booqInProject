package fr.uge.booqin.controller.book;

import fr.uge.booqin.service.book.AuthorService;
import fr.uge.booqin.service.book.BookService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

import java.util.Base64;
import java.util.Objects;

/// Spring controller to manage the book details.
///
/// ## Endpoints
///
/// - `GET /books/{id}` : Retrieves book details by book identifier.
///
/// ## Dependencies
///
/// - {@link BookService} : Service to retrieve book information.
/// - {@link AuthorService} : Service to retrieve author collection information.
@Controller
public class BookController {
    private final BookService bookService;
    private final AuthorService authorService;

    /// Initializes the controller with the book management service.
    ///
    /// @param bookService Service providing access to books.
    /// @param authorService Service providing access to author collections.
    /// @throws NullPointerException if `bookService` is null.
    public BookController(BookService bookService, AuthorService authorService) {
        this.bookService = Objects.requireNonNull(bookService);
        this.authorService = Objects.requireNonNull(authorService);
    }

    /// Retrieves a book by its identifier and puts its details into a model.
    ///
    /// @param id The identifier of the book to be retrieved.
    /// @param model The model containing the attributes for the view.
    /// @return The view `book/book-details` filled with book information.
    /// @throws ResponseStatusException if the book doesn't exist.
    @GetMapping("/books/{id}")
    public String getBook(@PathVariable long id, Model model) {
        var book = bookService.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "book.get.notFound"));
        if (book.getCover() != null) {
            model.addAttribute("coverImage", book.getCoverImage());
        }
        model.addAttribute("book", book);
        model.addAttribute("authorCollectionId", authorService.findAuthorCollectionId(book.getAuthor().getName()).orElseThrow());
        return "book/book-details";
    }
}
