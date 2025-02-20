package fr.uge.booqin.rest.book;

import fr.uge.booqin.model.book.BookDetailsDTO;
import fr.uge.booqin.model.search.*;
import fr.uge.booqin.service.book.BookService;
import fr.uge.booqin.service.collection.CollectionService;
import fr.uge.booqin.service.user.UserService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Base64;

/// # Book REST Controller
///
/// This REST controller provides an API endpoint to perform actions on books.
///
/// ## Endpoints
///
/// - `GET /api/v1/books/{id}`: Retrieves the details of a book based on its ID.
///
/// If the book is not found, a `BookNotFoundException` is thrown, resulting in an HTTP 404 status.
///

@RestController
@RequestMapping("/api/v1")
@AllArgsConstructor
public class BookRestController {

    private final BookService bookService;

    @GetMapping("books/{id}")
    public BookDetailsDTO getBookById(@PathVariable long id) {
        var book = bookService.findById(id).orElseThrow(() -> new BookNotFoundException(id));
        return BookDetailsDTO.from(book);
    }
}
