package fr.uge.booqin.controller.book;

import fr.uge.booqin.hibernate.entity.book.Book;
import fr.uge.booqin.service.book.BookService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

import java.util.Objects;

@Controller
public class BookController {
    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = Objects.requireNonNull(bookService);
    }

    @GetMapping("/books/{id}")
    public Book getBook(@PathVariable long id) {
        var optBook = bookService.findById(id);
        if (optBook.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "{book.get.notFound}" + " : " + id);
        }
        return optBook.orElseThrow();
    }
}
