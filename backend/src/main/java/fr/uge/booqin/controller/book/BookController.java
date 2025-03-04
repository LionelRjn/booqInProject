package fr.uge.booqin.controller.book;

import fr.uge.booqin.api.GoogleBooksAPI;
import fr.uge.booqin.api.OpenLibraryAPI;
import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.service.book.AuthorService;
import fr.uge.booqin.service.book.BookService;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;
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
@Controller
public class BookController {
    private final BookService bookService;
    private final AuthorService authorService;

    /// Initializes the controller with the book management service.
    ///
    /// @param bookService Service providing access to books.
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
            var coverImage = "data:image/jpeg;base64," + Base64.getEncoder().encodeToString(book.getCover());
            model.addAttribute("coverImage", coverImage);
        }
        model.addAttribute("book", book);
        return "book/book-details";
    }

    @GetMapping("/authors/collection/{id}")
    public String getCollection(@PathVariable long id, Model model) {
        var author = authorService.findByIdFetchBooks(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "author.get.notFound"));
        var collection = new BookCollection(author.getName() + "'s books", true, "", author.getBooks());
        collection.setUser(null);
        model.addAttribute("collection", collection);
        return "collection/collection-details";
    }
}
