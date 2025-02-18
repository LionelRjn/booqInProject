package fr.uge.booqin.controller.book;

import fr.uge.booqin.api.GoogleBooksAPI;
import fr.uge.booqin.api.OpenLibraryAPI;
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

@Controller
public class BookController {
    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = Objects.requireNonNull(bookService);
    }

    @GetMapping("/books/{id}")
    public String getBook(@PathVariable long id, Model model) {
        var optBook = bookService.findById(id);
        if (optBook.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "book.get.notFound");
        }
        var book = optBook.orElseThrow();
        if (book.getCover() != null) {
            var coverImage = "data:image/jpeg;base64," + Base64.getEncoder().encodeToString(book.getCover());
            model.addAttribute("coverImage", coverImage );
        }
        model.addAttribute("book", book);
        return "book/book-details";
    }

    @Bean
    WebClient getWebClient(WebClient.Builder defaultBuilder) {
        return defaultBuilder.exchangeStrategies(ExchangeStrategies.builder()
                .codecs(configurer -> configurer
                        .defaultCodecs()
                        .maxInMemorySize(16 * 1024 * 1024)).build()).build();
    }

    @Bean
    public GoogleBooksAPI getGoogleBooksAPI(WebClient webClient) {
        return new GoogleBooksAPI(webClient);
    }

    @Bean
    public OpenLibraryAPI getOpenLibraryAPI(WebClient webClient) {
        return new OpenLibraryAPI(webClient);
    }
}
